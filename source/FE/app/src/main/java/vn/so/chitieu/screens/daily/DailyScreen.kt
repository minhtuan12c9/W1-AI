package vn.so.chitieu.screens.daily

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.so.chitieu.demo.*
import vn.so.chitieu.ui.*
import java.time.LocalDate

@Composable
fun DailyScreen(ledger: DemoLedger, onBack: () -> Unit, onPlanChange: (LocalDate, DayPlan) -> Unit) {
    var dateText by rememberSaveable { mutableStateOf(ledger.reviewDate.toString()) }
    var editingPlan by rememberSaveable { mutableStateOf(false) }
    val budget = ledger.budget
    val date = LocalDate.parse(dateText).coerceIn(budget.start, budget.end)
    val pending = ledger.pending.filter { it.date == date }.sumOf { it.amount }
    val knownSpend = SpendingGroup.entries.sumOf { ledger.daySpent(date, it) }
    val changes = SpendingGroup.entries.mapNotNull { ledger.dayVariance(date, it) }
    val fullPlan = changes.size == SpendingGroup.entries.size
    val cumulative = ledger.accumulatedVariance(date)

    Page {
        PageTitle("Theo dõi hằng ngày", "Kỳ ${ledger.periodLabel}", onBack)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(onClick = { dateText = date.minusDays(1).toString() }, enabled = date > budget.start) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Ngày trước")
            }
            Box(Modifier.weight(1f)) {
                DateField("Ngày", date) { dateText = it.coerceIn(budget.start, budget.end).toString() }
            }
            IconButton(onClick = { dateText = date.plusDays(1).toString() }, enabled = date < budget.end) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, "Ngày sau")
            }
        }
        Panel(color = Sage) {
            Text("Tổng chi trong ngày", color = Green)
            Text(money(knownSpend + pending), style = MaterialTheme.typography.headlineMedium)
            AmountLine("Còn lại trong hai nhóm", money(ledger.remaining(date)))
            AmountLine("So với dự kiến ngày", if (fullPlan) signedMoney(changes.sum()) else "Chưa đủ dự kiến")
            AmountLine("Lũy kế các mục đã đặt dự kiến", cumulative?.let(::signedMoney) ?: "Chưa có dự kiến")
            if (pending > 0) AmountLine("Khoản chờ phân loại", money(pending), Copper)
        }
        SectionTitle("Chi tiết theo nhóm", "Sửa dự kiến") { editingPlan = true }
        SpendingGroup.entries.forEach { group ->
            val planned = ledger.plans[date]?.amount(group)
            Panel {
                Text(group.title, style = MaterialTheme.typography.titleMedium)
                AmountLine("Dự kiến ngày", planned?.let(::money) ?: "Chưa có dự kiến")
                AmountLine("Thực chi ngày", money(ledger.daySpent(date, group)))
                val received = ledger.received(group, date)
                if (received > 0L) AmountLine("Đã cộng trong kỳ đến ngày này", signedMoney(received), Green)
                AmountLine("Còn lại cuối ngày", money(ledger.fundedLimit(group, date) - ledger.spent(group, date)))
                val variance = ledger.dayVariance(date, group)
                AmountLine("So với dự kiến", variance?.let(::signedMoney) ?: "—", if ((variance ?: 0) < 0) Copper else Green)
                val spending = ledger.inPeriodExpenses().filter { it.date == date && it.category?.group == group }
                if (spending.isNotEmpty()) {
                    HorizontalDivider()
                    spending.groupBy { it.category }.forEach { (category, entries) ->
                        AmountLine(category?.title.orEmpty(), money(entries.sumOf { it.amount }))
                    }
                }
            }
        }
        Panel { AmountLine("Tiết kiệm dự kiến của kỳ", money(budget.plannedSavings), Green) }
    }

    if (editingPlan) {
        val plan = ledger.plans[date]
        var essentials by rememberSaveable(date.toString()) { mutableStateOf(plan?.essentials?.toString().orEmpty()) }
        var personal by rememberSaveable(date.toString()) { mutableStateOf(plan?.personal?.toString().orEmpty()) }
        AlertDialog(
            onDismissRequest = { editingPlan = false }, title = { Text("Dự kiến ngày ${shortDate(date)}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MoneyField("Nhu cầu bắt buộc", essentials, { essentials = it })
                    MoneyField("Chi tiêu cá nhân", personal, { personal = it })
                    Text("Để trống nếu chưa có dự kiến.")
                }
            },
            confirmButton = { TextButton(onClick = {
                onPlanChange(date, DayPlan(essentials.toLongOrNull(), personal.toLongOrNull()))
                editingPlan = false
            }) { Text("Lưu dự kiến") } },
            dismissButton = { TextButton(onClick = { editingPlan = false }) { Text("Hủy") } },
        )
    }
}
