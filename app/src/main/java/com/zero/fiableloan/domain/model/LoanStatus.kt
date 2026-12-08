package com.zero.fiableloan.domain.model

enum class LoanStatus {
    ACTIVE,             // Aún no se devuelve
    RETURNED_ON_TIME,   // Devuelto a tiempo y en buen estado
    RETURNED_LATE,      // Devuelto tarde
    DAMAGED             // Devuelto con daños o incompleto
}