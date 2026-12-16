package kz.student.finance.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kz.student.finance.data.Finance
import kz.student.finance.data.Repository
import kz.student.finance.data.Summary
import kz.student.finance.data.Transaction
import kz.student.finance.data.TxType

/** Всё, что нужно экранам для выбранного месяца. */
data class UiState(
    val monthKey: Int,
    val monthTitle: String,
    val transactions: List<Transaction>,
    val summary: Summary,
    val expenseByCategory: List<Pair<String, Long>>,
    val incomeByCategory: List<Pair<String, Long>>
)

/**
 * ViewModel хранит все операции и выбранный месяц.
 * Экран только показывает UiState и вызывает методы: add, delete, prevMonth, nextMonth.
 * ViewModel переживает поворот экрана, поэтому ничего не теряется.
 */
class FinanceViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Repository(app)
    private var all: List<Transaction> = repo.load()
    private var month: Int = Finance.monthKey(System.currentTimeMillis())

    private val _state = MutableStateFlow(buildState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun add(type: TxType, amount: Long, category: String, note: String, date: Long) {
        val tx = Transaction(
            id = System.currentTimeMillis(),
            type = type,
            amount = amount,
            category = category,
            note = note.trim(),
            date = date
        )
        all = all + tx
        repo.save(all)
        month = Finance.monthKey(date) // показываем месяц добавленной операции
        refresh()
    }

    fun delete(id: Long) {
        all = all.filterNot { it.id == id }
        repo.save(all)
        refresh()
    }

    fun prevMonth() { month -= 1; refresh() }
    fun nextMonth() { month += 1; refresh() }

    private fun refresh() {
        _state.value = buildState()
    }

    /** Пересчёт всех цифр для выбранного месяца. */
    private fun buildState(): UiState {
        val list = Finance.forMonth(all, month)
        return UiState(
            monthKey = month,
            monthTitle = Finance.monthTitle(month),
            transactions = list,
            summary = Finance.summary(list),
            expenseByCategory = Finance.byCategory(list, TxType.EXPENSE),
            incomeByCategory = Finance.byCategory(list, TxType.INCOME)
        )
    }
}
