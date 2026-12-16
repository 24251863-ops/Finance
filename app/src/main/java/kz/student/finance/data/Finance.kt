package kz.student.finance.data

import java.util.Calendar

/** Итоги за период. */
data class Summary(val income: Long, val expense: Long) {
    val balance: Long get() = income - expense
}

/**
 * Все расчёты приложения в одном месте. Здесь нет ничего от Android-экрана,
 * поэтому эти функции проверяются обычными тестами JUnit.
 */
object Finance {

    private val months = listOf(
        "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
        "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    )

    /** 1250000 → «1 250 000 ₸», −5000 → «−5 000 ₸». */
    fun formatTenge(amount: Long): String {
        val digits = kotlin.math.abs(amount).toString()
        val grouped = digits.reversed().chunked(3).joinToString(" ").reversed()
        val sign = if (amount < 0) "−" else ""
        return "$sign$grouped ₸"
    }

    /** Сумма доходов и расходов по списку операций. */
    fun summary(list: List<Transaction>): Summary = Summary(
        income = list.filter { it.type == TxType.INCOME }.sumOf { it.amount },
        expense = list.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
    )

    /** Суммы по категориям нужного типа, от большей к меньшей. */
    fun byCategory(list: List<Transaction>, type: TxType): List<Pair<String, Long>> =
        list.filter { it.type == type }
            .groupBy { it.category }
            .map { (category, items) -> category to items.sumOf { it.amount } }
            .sortedByDescending { it.second }

    /** Доля в процентах, округлённая до целого: 250 из 1000 → 25. */
    fun percent(part: Long, total: Long): Int =
        if (total == 0L) 0 else Math.round(part * 100.0 / total).toInt()

    /** Номер месяца: год × 12 + месяц. Удобно сравнивать и листать (+1 / −1). */
    fun monthKey(millis: Long): Int {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        return c.get(Calendar.YEAR) * 12 + c.get(Calendar.MONTH)
    }

    fun monthTitle(key: Int): String = "${months[key % 12]} ${key / 12}"

    /** Операции только за выбранный месяц, новые сверху. */
    fun forMonth(list: List<Transaction>, key: Int): List<Transaction> =
        list.filter { monthKey(it.date) == key }.sortedByDescending { it.date }

    /** Сумма из поля ввода: «12 500» → 12500. Пусто, ноль или буквы → null. */
    fun parseAmount(text: String): Long? {
        val clean = text.replace(" ", "")
        if (clean.isEmpty() || clean.length > 12 || !clean.all { it.isDigit() }) return null
        return clean.toLong().takeIf { it > 0 }
    }
}
