package kz.student.finance.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kz.student.finance.data.Categories
import kz.student.finance.data.Finance
import kz.student.finance.data.Transaction
import kz.student.finance.data.TxType

private val IncomeColor = Color(0xFF2E7D32)
private val ExpenseColor = Color(0xFFC62828)

private fun formatDate(millis: Long): String =
    SimpleDateFormat("dd.MM.yyyy", Locale("ru")).format(Date(millis))

// ============================================================
// Переключатель месяца: ‹ Декабрь 2026 ›
// ============================================================
@Composable
fun MonthSwitcher(title: String, onPrev: () -> Unit, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrev) { Icon(Icons.Default.ChevronLeft, "Предыдущий месяц") }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        IconButton(onClick = onNext) { Icon(Icons.Default.ChevronRight, "Следующий месяц") }
    }
}

// ============================================================
// Экран 1. Операции: баланс за месяц и список операций
// ============================================================
@Composable
fun OperationsScreen(state: UiState, vm: FinanceViewModel, onAdd: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            MonthSwitcher(state.monthTitle, vm::prevMonth, vm::nextMonth)

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Баланс за месяц", style = MaterialTheme.typography.labelLarge)
                    Text(
                        Finance.formatTenge(state.summary.balance),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.summary.balance < 0) ExpenseColor else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text("Доходы", style = MaterialTheme.typography.labelMedium)
                            Text(Finance.formatTenge(state.summary.income), color = IncomeColor, fontWeight = FontWeight.SemiBold)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Расходы", style = MaterialTheme.typography.labelMedium)
                            Text(Finance.formatTenge(state.summary.expense), color = ExpenseColor, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            if (state.transactions.isEmpty()) {
                Text(
                    "За этот месяц операций нет.\nНажмите «+», чтобы добавить доход или расход.",
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
            LazyColumn(Modifier.weight(1f)) {
                items(state.transactions, key = { it.id }) { tx ->
                    TransactionRow(tx, onDelete = { vm.delete(tx.id) })
                    HorizontalDivider()
                }
            }
        }
        FloatingActionButton(
            onClick = onAdd,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.Add, "Добавить операцию") }
    }
}

@Composable
private fun TransactionRow(tx: Transaction, onDelete: () -> Unit) {
    val income = tx.type == TxType.INCOME
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(tx.category, fontWeight = FontWeight.SemiBold)
            val details = listOf(formatDate(tx.date), tx.note).filter { it.isNotBlank() }.joinToString(" · ")
            Text(details, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
        Text(
            (if (income) "+" else "−") + Finance.formatTenge(tx.amount),
            color = if (income) IncomeColor else ExpenseColor,
            fontWeight = FontWeight.SemiBold
        )
        IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Удалить") }
    }
}

// ============================================================
// Экран 2. Статистика по категориям
// ============================================================
@Composable
fun StatsScreen(state: UiState, vm: FinanceViewModel) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(rememberScrollState())
    ) {
        MonthSwitcher(state.monthTitle, vm::prevMonth, vm::nextMonth)
        CategoryBlock("Расходы по категориям", state.expenseByCategory, state.summary.expense, ExpenseColor)
        Spacer(Modifier.height(16.dp))
        CategoryBlock("Доходы по категориям", state.incomeByCategory, state.summary.income, IncomeColor)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun CategoryBlock(title: String, rows: List<Pair<String, Long>>, total: Long, color: Color) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text("Итого: ${Finance.formatTenge(total)}", color = color, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            if (rows.isEmpty()) Text("Нет данных за месяц", color = Color.Gray)
            rows.forEach { (category, amount) ->
                val pct = Finance.percent(amount, total)
                Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text(category, Modifier.weight(1f))
                    Text("${Finance.formatTenge(amount)} · $pct%")
                }
                LinearProgressIndicator(
                    progress = { pct / 100f },
                    color = color,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                )
            }
        }
    }
}

// ============================================================
// Экран 3. Добавление операции
// ============================================================
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(vm: FinanceViewModel, onDone: () -> Unit) {
    var type by rememberSaveable { mutableStateOf(TxType.EXPENSE) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Новая операция", style = MaterialTheme.typography.headlineSmall)

        // Тип: расход или доход. При смене типа категория сбрасывается.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = type == TxType.EXPENSE,
                onClick = { type = TxType.EXPENSE; category = "" },
                label = { Text("Расход") }
            )
            FilterChip(
                selected = type == TxType.INCOME,
                onClick = { type = TxType.INCOME; category = "" },
                label = { Text("Доход") }
            )
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { new -> amountText = new.filter { it.isDigit() }.take(12) },
            label = { Text("Сумма, ₸") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Категория", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Categories.forType(type).forEach { c ->
                FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
            }
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(60) },
            label = { Text("Комментарий (необязательно)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedButton(onClick = { showDatePicker = true }) {
            Icon(Icons.Default.DateRange, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Дата: ${formatDate(date)}")
        }

        if (error.isNotEmpty()) Text(error, color = ExpenseColor)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onDone) { Text("Отмена") }
            Button(onClick = {
                val amount = Finance.parseAmount(amountText)
                error = when {
                    amount == null -> "Введите сумму больше нуля"
                    category.isEmpty() -> "Выберите категорию"
                    else -> ""
                }
                if (error.isEmpty() && amount != null) {
                    vm.add(type, amount, category, note, date)
                    onDone()
                }
            }) { Text("Сохранить") }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = date)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { date = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Отмена") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
