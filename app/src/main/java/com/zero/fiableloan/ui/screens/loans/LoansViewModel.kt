package com.zero.fiableloan.ui.screens.loans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zero.fiableloan.domain.model.Loan
import com.zero.fiableloan.domain.model.LoanType
import com.zero.fiableloan.domain.usecase.CalculateReliabilityUseCase
import com.zero.fiableloan.domain.usecase.CreateLoanUseCase
import com.zero.fiableloan.domain.usecase.GetLoansUseCase
import com.zero.fiableloan.domain.usecase.MarkLoanReturnedUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoansViewModel(
    private val getLoansUseCase: GetLoansUseCase,
    private val createLoanUseCase: CreateLoanUseCase,
    private val markLoanReturnedUseCase: MarkLoanReturnedUseCase,
    private val calculateReliabilityUseCase: CalculateReliabilityUseCase
) : ViewModel() {

    private val dayMillis = 86_400_000L

    private val _uiState = MutableStateFlow(LoansUiState())
    val uiState: StateFlow<LoansUiState> = _uiState.asStateFlow()

    init {
        observeLoans()
    }

    private fun observeLoans() {
        viewModelScope.launch {
            getLoansUseCase().collect { loans ->
                val now = System.currentTimeMillis()
                val distinctPeople = loans.map { it.personName.trim() }.distinct()
                val reliabilityMap = distinctPeople.associateWith { person ->
                    calculateReliabilityUseCase(
                        personName = person,
                        loans = loans,
                        nowMillis = now
                    )
                }

                _uiState.update { state ->
                    state.copy(
                        loans = loans,
                        reliabilitiesByPerson = reliabilityMap
                    )
                }
            }
        }
    }

    fun onFilterSelected(filter: LoanFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun onTogglePersonFilter(personName: String) {
        _uiState.update { state ->
            val nextPerson = if (state.selectedPersonForReliability.equals(personName, ignoreCase = true)) {
                null
            } else {
                personName
            }
            state.copy(selectedPersonForReliability = nextPerson)
        }
    }

    fun onOpenCreateDialog() {
        _uiState.update { it.copy(showCreateDialog = true, errorMessage = null) }
    }

    fun onDismissCreateDialog() {
        _uiState.update { it.copy(showCreateDialog = false, errorMessage = null) }
    }

    fun onCreateLoan(title: String, personName: String, type: LoanType, daysUntilDue: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val now = System.currentTimeMillis()
            val dueMillis = now + (daysUntilDue.coerceAtLeast(1) * dayMillis)

            val result = createLoanUseCase(
                title = title,
                personName = personName,
                type = type,
                dueDateMillis = dueMillis,
                createdAtMillis = now
            )

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showCreateDialog = false,
                            feedbackMessage = "Préstamo registrado"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "No se pudo crear el préstamo"
                        )
                    }
                }
            )
        }
    }

    fun onOpenCloseDialog(loan: Loan) {
        _uiState.update { it.copy(loanToClose = loan, errorMessage = null) }
    }

    fun onDismissCloseDialog() {
        _uiState.update { it.copy(loanToClose = null, errorMessage = null) }
    }

    fun onConfirmCloseLoan(loanId: String, isDamaged: Boolean, conditionNotes: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = markLoanReturnedUseCase(
                loanId = loanId,
                isDamaged = isDamaged,
                conditionNotes = conditionNotes
            )

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            loanToClose = null,
                            feedbackMessage = "Devolución registrada y fiabilidad actualizada"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "No se pudo cerrar el préstamo"
                        )
                    }
                }
            )
        }
    }

    fun onConsumeFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    companion object {
        fun factory(
            getLoansUseCase: GetLoansUseCase,
            createLoanUseCase: CreateLoanUseCase,
            markLoanReturnedUseCase: MarkLoanReturnedUseCase,
            calculateReliabilityUseCase: CalculateReliabilityUseCase
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LoansViewModel(
                    getLoansUseCase = getLoansUseCase,
                    createLoanUseCase = createLoanUseCase,
                    markLoanReturnedUseCase = markLoanReturnedUseCase,
                    calculateReliabilityUseCase = calculateReliabilityUseCase
                ) as T
            }
        }
    }
}