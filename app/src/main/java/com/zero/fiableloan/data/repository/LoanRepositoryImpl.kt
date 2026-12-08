package com.zero.fiableloan.data.repository

import com.zero.fiableloan.data.datasource.InMemoryLoanDataSource
import com.zero.fiableloan.domain.model.Loan
import com.zero.fiableloan.domain.model.LoanStatus
import com.zero.fiableloan.domain.repository.LoanRepository
import kotlinx.coroutines.flow.Flow

class LoanRepositoryImpl(
    private val dataSource: InMemoryLoanDataSource
) : LoanRepository {

    override fun observeLoans(): Flow<List<Loan>> = dataSource.loans

    override suspend fun getLoanById(id: String): Loan? = dataSource.getById(id)

    override suspend fun createLoan(loan: Loan): Result<Unit> {
        return try {
            dataSource.insert(loan)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun closeLoan(
        loanId: String,
        finalStatus: LoanStatus,
        returnedAtMillis: Long,
        conditionNotes: String
    ): Result<Unit> {
        return try {
            val ok = dataSource.updateClosedLoan(
                loanId = loanId,
                finalStatus = finalStatus,
                returnedAtMillis = returnedAtMillis,
                conditionNotes = conditionNotes
            )
            if (ok) {
                Result.success(Unit)
            } else {
                Result.failure(NoSuchElementException("No se encontró el préstamo con id $loanId"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}