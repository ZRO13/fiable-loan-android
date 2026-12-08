package com.zero.fiableloan.domain.usecase

import com.zero.fiableloan.domain.model.LoanStatus
import com.zero.fiableloan.domain.repository.LoanRepository

class MarkLoanReturnedUseCase(
    private val repository: LoanRepository
) {
    suspend operator fun invoke(
        loanId: String,
        isDamaged: Boolean,
        conditionNotes: String,
        returnedAtMillis: Long = System.currentTimeMillis()
    ): Result<Unit> {
        if (loanId.isBlank()) {
            return Result.failure(IllegalArgumentException("ID de préstamo inválido"))
        }

        val existingLoan = repository.getLoanById(loanId)
            ?: return Result.failure(NoSuchElementException("Préstamo no encontrado"))

        val finalStatus = when {
            isDamaged -> LoanStatus.DAMAGED
            returnedAtMillis > existingLoan.dueDateMillis -> LoanStatus.RETURNED_LATE
            else -> LoanStatus.RETURNED_ON_TIME
        }

        return repository.closeLoan(
            loanId = loanId,
            finalStatus = finalStatus,
            returnedAtMillis = returnedAtMillis,
            conditionNotes = conditionNotes.trim()
        )
    }
}