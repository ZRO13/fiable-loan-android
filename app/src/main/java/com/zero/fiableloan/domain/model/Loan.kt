package com.zero.fiableloan.domain.model

data class Loan(
    val id: String,
    val title: String,
    val personName: String,
    val type: LoanType,
    val status: LoanStatus,
    val createdAtMillis: Long,
    val dueDateMillis: Long,
    val returnedAtMillis: Long? = null,
    val returnConditionNotes: String = ""
) {
    fun isOverdue(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return status == LoanStatus.ACTIVE && nowMillis > dueDateMillis
    }
}