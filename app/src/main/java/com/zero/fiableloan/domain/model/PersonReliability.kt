package com.zero.fiableloan.domain.model

data class PersonReliability(
    val personName: String,
    val score: Int,           // 0 a 100
    val totalLoans: Int,
    val onTimeCount: Int,
    val lateCount: Int,
    val damagedCount: Int
)