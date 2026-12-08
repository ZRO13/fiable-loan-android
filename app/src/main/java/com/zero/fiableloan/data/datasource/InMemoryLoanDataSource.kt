package com.zero.fiableloan.data.datasource

import com.zero.fiableloan.domain.model.Loan
import com.zero.fiableloan.domain.model.LoanStatus
import com.zero.fiableloan.domain.model.LoanType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InMemoryLoanDataSource {

    private val dayMillis = 86_400_000L
    private val now = System.currentTimeMillis()

    private val _loans = MutableStateFlow(
        listOf(
            Loan(
                id = "1",
                title = "Cargador USB-C 65W",
                personName = "Carlos",
                type = LoanType.LENT,
                status = LoanStatus.ACTIVE,
                createdAtMillis = now - 2 * dayMillis,
                dueDateMillis = now + 3 * dayMillis
            ),
            Loan(
                id = "2",
                title = "Libro Clean Architecture",
                personName = "Lucía",
                type = LoanType.BORROWED,
                status = LoanStatus.RETURNED_ON_TIME,
                createdAtMillis = now - 10 * dayMillis,
                dueDateMillis = now - 3 * dayMillis,
                returnedAtMillis = now - 4 * dayMillis,
                returnConditionNotes = "Sin subrayados ni golpes"
            ),
            Loan(
                id = "3",
                title = "Mando inalámbrico",
                personName = "Carlos",
                type = LoanType.LENT,
                status = LoanStatus.RETURNED_LATE,
                createdAtMillis = now - 14 * dayMillis,
                dueDateMillis = now - 7 * dayMillis,
                returnedAtMillis = now - 5 * dayMillis,
                returnConditionNotes = "Volvió 2 días tarde, funciona bien"
            )
        )
    )

    val loans: StateFlow<List<Loan>> = _loans.asStateFlow()

    suspend fun getById(id: String): Loan? {
        return _loans.value.find { it.id == id }
    }

    suspend fun insert(loan: Loan) {
        _loans.update { current -> listOf(loan) + current }
    }

    suspend fun updateClosedLoan(
        loanId: String,
        finalStatus: LoanStatus,
        returnedAtMillis: Long,
        conditionNotes: String
    ): Boolean {
        var updated = false
        _loans.update { current ->
            current.map { item ->
                if (item.id == loanId) {
                    updated = true
                    item.copy(
                        status = finalStatus,
                        returnedAtMillis = returnedAtMillis,
                        returnConditionNotes = conditionNotes
                    )
                } else {
                    item
                }
            }
        }
        return updated
    }
}