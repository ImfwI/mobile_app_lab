package com.example.lab_app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseRulesTest {
    @Test fun acceptsAmountAndNormalizesTitle() {
        assertEquals(
            ExpenseInputResult.Accepted("Обед", 12345L),
            validateExpense("  Обед  ", "123,45")
        )
    }

    @Test fun rejectsBlankTitle() {
        assertEquals(ExpenseInputResult.Rejected(Reason.EMPTY_TITLE), validateExpense("  ", "10"))
    }

    @Test fun rejectsInvalidAndOutOfRangeAmounts() {
        listOf("", "abc", "0", "-1", "1000000.01").forEach {
            assertTrue(validateExpense("Покупка", it) is ExpenseInputResult.Rejected)
        }
    }

    @Test fun acceptsUpperBoundary() {
        assertEquals(
            ExpenseInputResult.Accepted("Покупка", 100_000_000L),
            validateExpense("Покупка", "1000000")
        )
    }
}
