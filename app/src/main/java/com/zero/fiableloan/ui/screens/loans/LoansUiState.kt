package com.zero.fiableloan.ui.screens.loans

import com.zero.fiableloan.domain.model.Loan
import com.zero.fiableloan.domain.model.LoanType
import com.zero.fiableloan.domain.model.PersonReliability

enum class LoanFilter {
    ALL,
    ACTIVE,
    CLOSED
}

data class LoansUiState(
    val loans: List<Loan> = emptyList(),
    val selectedFilter: LoanFilter = LoanFilter.ALL,
    val reliabilitiesByPerson: Map<String, PersonReliability> = emptyMap(),
    val selectedPersonForReliability: String? = null,
    val showCreateDialog: Boolean = false,
    val loanToClose: Loan? = null,
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
) {
    val filteredLoans: List<Loan>
        get() {
            val byStatus = when (selectedFilter) {
                LoanFilter.ALL -> loans
                LoanFilter.ACTIVE -> loans.filter { it.status.name == "ACTIVE" }
                LoanFilter.CLOSED -> loans.filter { it.status.name != "ACTIVE" }
            }
            return selectedPersonForReliability?.let { person ->
                byStatus.filter { it.personName.equals(person, ignoreCase = true) }
            } ?: byStatus
        }
}

data class NewLoanDraft(
    val title: String = "",
    val personName: String = "",
    val type: LoanType = LoanType.LENT,
    val daysUntilDue: Int = 7
)