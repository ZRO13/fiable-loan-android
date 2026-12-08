package com.zero.fiableloan.domain.repository

import com.zero.fiableloan.domain.model.Loan
import com.zero.fiableloan.domain.model.LoanStatus
import kotlinx.coroutines.flow.Flow

interface LoanRepository {
    fun observeLoans(): Flow<List<Loan>>
    suspend fun getLoanById(id: String): Loan?
    suspend fun createLoan(loan: Loan): Result<Unit>
    suspend fun closeLoan(
        loanId: String,
        finalStatus: LoanStatus,
        returnedAtMillis: Long,
        conditionNotes: String
    ): Result<Unit>
}