package com.example.lab_app

import java.math.BigDecimal
import java.math.RoundingMode

sealed interface ExpenseInputResult {
    data class Accepted(val title: String, val amountKopecks: Long) : ExpenseInputResult
    data class Rejected(val reason: Reason) : ExpenseInputResult
}

enum class Reason { EMPTY_TITLE, INVALID_AMOUNT }

fun validateExpense(title: String, amountText: String): ExpenseInputResult {
    if (title.isBlank()) return ExpenseInputResult.Rejected(Reason.EMPTY_TITLE)
    val amount = amountText.trim().replace(',', '.').toBigDecimalOrNull()
    if (amount == null || amount <= BigDecimal.ZERO || amount > BigDecimal("1000000")) {
        return ExpenseInputResult.Rejected(Reason.INVALID_AMOUNT)
    }
    val kopecks = amount.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact()
    return ExpenseInputResult.Accepted(title.trim(), kopecks)
}
