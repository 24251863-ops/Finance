package kz.student.finance.data

/** Тип операции. */
enum class TxType { INCOME, EXPENSE }

/**
 * Одна операция: доход или расход.
 * amount — сумма в тенге (целое число, всегда положительное).
 * date — дата в миллисекундах с 1970 года.
 */
data class Transaction(
    val id: Long,
    val type: TxType,
    val amount: Long,
    val category: String,
    val note: String,
    val date: Long
)

/** Списки категорий для выбора при добавлении операции. */
object Categories {
    val expense = listOf(
        "Продукты", "Кафе и рестораны", "Транспорт", "Жильё и коммуналка",
        "Связь и интернет", "Здоровье", "Одежда", "Развлечения", "Образование", "Другое"
    )
    val income = listOf(
        "Зарплата", "Подработка", "Подарок", "Проценты по депозиту", "Другое"
    )

    fun forType(type: TxType) = if (type == TxType.INCOME) income else expense
}
