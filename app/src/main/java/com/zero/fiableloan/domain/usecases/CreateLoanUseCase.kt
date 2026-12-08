package com.zero.fiableloan.domain.usecase

import com.zero.fiableloan.domain.model.Loan
import com.zero.fiableloan.domain.model.LoanStatus
import com.zero.fiableloan.domain.model.LoanType
import com.zero.fiableloan.domain.repository.LoanRepository
import java.util.UUID

class CreateLoanUseCase(
    private val repository: LoanRepository
) {
    suspend operator fun invoke(
        title: String,
        personName: String,
        type: LoanType,
        dueDateMillis: Long,
        createdAtMillis: Long = System.currentTimeMillis()
    ): Result<Unit> {
        val cleanTitle = title.trim()
        val cleanPerson = personName.trim()

        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("El nombre del ítem es obligatorio"))
        }
        if (cleanPerson.isEmpty()) {
            return Result.failure(IllegalArgumentException("El nombre de la persona es obligatorio"))
        }
        if (dueDateMillis <= createdAtMillis) {
            return Result.failure(IllegalArgumentException("La fecha límite debe ser posterior a la creación"))
        }

        val loan = Loan(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            personName = cleanPerson,
            type = type,
            status = LoanStatus.ACTIVE,
            createdAtMillis = createdAtMillis,
            dueDateMillis = dueDateMillis
        )

        return repository.createLoan(loan)
    }
}