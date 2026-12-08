package com.zero.fiableloan.domain.usecase

import com.zero.fiableloan.domain.model.Loan
import com.zero.fiableloan.domain.model.LoanStatus
import com.zero.fiableloan.domain.model.PersonReliability

class CalculateReliabilityUseCase {

    operator fun invoke(
        personName: String,
        loans: List<Loan>,
        nowMillis: Long = System.currentTimeMillis()
    ): PersonReliability {
        val personLoans = loans.filter {
            it.personName.equals(personName.trim(), ignoreCase = true)
        }

        if (personLoans.isEmpty()) {
            return PersonReliability(
                personName = personName.trim(),
                score = 100,
                totalLoans = 0,
                onTimeCount = 0,
                lateCount = 0,
                damagedCount = 0
            )
        }

        val onTimeCount = personLoans.count { it.status == LoanStatus.RETURNED_ON_TIME }
        val lateCount = personLoans.count {
            it.status == LoanStatus.RETURNED_LATE || it.isOverdue(nowMillis)
        }
        val damagedCount = personLoans.count { it.status == LoanStatus.DAMAGED }

        // Base 100: penaliza retrasos/vencidos (-15) y daños (-25)
        val rawScore = 100 - (lateCount * 15) - (damagedCount * 25)
        val clampedScore = rawScore.coerceIn(0, 100)

        return PersonReliability(
            personName = personLoans.first().personName,
            score = clampedScore,
            totalLoans = personLoans.size,
            onTimeCount = onTimeCount,
            lateCount = lateCount,
            damagedCount = damagedCount
        )
    }
}