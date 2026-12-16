package kz.student.finance

import kz.student.finance.data.Finance
import kz.student.finance.data.Transaction
import kz.student.finance.data.TxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Автоматические проверки расчётов: запускаются при каждой сборке на GitHub. */
class FinanceTest {

    private fun tx(type: TxType, amount: Long, category: String) =
        Transaction(id = amount, type = type, amount = amount, category = category, note = "", date = 0L)

    private val sample = listOf(
        tx(TxType.INCOME, 450_000, "Зарплата"),
        tx(TxType.EXPENSE, 120_000, "Жильё и коммуналка"),
        tx(TxType.EXPENSE, 60_000, "Продукты"),
        tx(TxType.EXPENSE, 20_000, "Продукты")
    )

    @Test fun formatThousands() = assertEquals("1 250 000 ₸", Finance.formatTenge(1_250_000))
    @Test fun formatSmall() = assertEquals("500 ₸", Finance.formatTenge(500))
    @Test fun formatNegative() = assertEquals("−5 000 ₸", Finance.formatTenge(-5_000))

    @Test fun summary() {
        val s = Finance.summary(sample)
        assertEquals(450_000L, s.income)
        assertEquals(200_000L, s.expense)
        assertEquals(250_000L, s.balance)
    }

    @Test fun byCategorySortedAndSummed() {
        val rows = Finance.byCategory(sample, TxType.EXPENSE)
        assertEquals("Жильё и коммуналка" to 120_000L, rows[0])
        assertEquals("Продукты" to 80_000L, rows[1])
    }

    @Test fun percent() = assertEquals(40, Finance.percent(80_000, 200_000))
    @Test fun percentOfZero() = assertEquals(0, Finance.percent(0, 0))

    @Test fun parseAmount() = assertEquals(12_500L, Finance.parseAmount("12 500"))
    @Test fun parseZero() = assertNull(Finance.parseAmount("0"))
    @Test fun parseEmpty() = assertNull(Finance.parseAmount(""))
}
