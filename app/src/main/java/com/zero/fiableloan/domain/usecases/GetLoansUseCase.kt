package com.zero.fiableloan.domain.usecase

import com.zero.fiableloan.domain.model.Loan
import com.zero.fiableloan.domain.repository.LoanRepository
import kotlinx.coroutines.flow.Flow

class GetLoansUseCase(
    private val repository: LoanRepository
) {
    operator fun invoke(): Flow<List<Loan>> = repository.observeLoans()
}