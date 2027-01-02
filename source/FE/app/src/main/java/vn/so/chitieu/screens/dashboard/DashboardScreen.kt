package vn.so.chitieu.screens.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import vn.so.chitieu.demo.*
import vn.so.chitieu.ui.*

@Composable
fun DashboardScreen(
    ledger: DemoLedger,
    onPending: () -> Unit,
    onDaily: () -> Unit,
    onBudget: () -> Unit,
    onTransactions: () -> Unit,
) {
    Page(bottomPadding = 82.dp) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("SỔ CHI TIÊU", style = MaterialTheme.typography.labelLarge, color = Green)
            if (ledger.showSampleData) {
                Surface(shape = CircleShape, color = Sage) {
                    Text("Dữ liệu mẫu", Modifier.padding(horizontal = 11.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium, color = Green)
                }
            }
        }
        PageTitle("Tổng quan", "Kỳ ngân sách ${ledger.periodLabel}")
        BalanceCard(ledger)
        if (ledger.pending.isNotEmpty()) {
            Panel(color = Peach) {
                ActionRow(Icons.Default.Notifications, "Chờ phân loại", "${ledger.pending.size} khoản cần chọn danh mục", onPending)
            }
        }
        SectionTitle("Ngân sách theo nhóm", "Chi tiết", onBudget)
        SpendingGroup.entries.forEach { group ->
            GroupBudgetCard(group, ledger.spent(group), ledger.fundedLimit(group), ledger.received(group))
        }
        Panel {
            ActionRow(Icons.Default.DateRange, "Theo dõi hằng ngày", "Xem dự kiến, thực chi và số còn lại", onDaily)
        }
        SectionTitle("Giao dịch gần đây", "Xem tất cả", onTransactions)
        val recent = ledger.entries.filterNot { it.pending }.sortedByDescending { it.date }.take(3)
        if (recent.isEmpty()) {
            EmptyPanel("Chưa có giao dịch", "Bấm dấu cộng để thêm giao dịch đầu tiên.")
        } else {
            Panel {
                recent.forEach { entry ->
                    AmountLine(entry.title, if (entry.kind == EntryKind.Income) signedMoney(entry.amount) else money(entry.amount))
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(ledger: DemoLedger) {
    val recorded = ledger.inPeriodExpenses().sumOf { it.amount }
    val allocated = SpendingGroup.entries.sumOf { ledger.fundedLimit(it) }
    val spent = SpendingGroup.entries.sumOf { ledger.spent(it) }
    val fraction = if (allocated > 0) (spent.toFloat() / allocated).coerceIn(0f, 1f) else 0f
    Box(
        Modifier.fillMaxWidth().clip(CardShape)
            .background(Brush.linearGradient(listOf(Forest, Green)))
            .padding(horizontal = 18.dp, vertical = 20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Ngân sách chi còn lại", color = Mint)
                    Text(money(ledger.remaining()), color = Color.White, style = MaterialTheme.typography.headlineMedium)
                }
                Canvas(Modifier.size(54.dp)) {
                    val stroke = 5.dp.toPx()
                    val origin = Offset(stroke / 2, stroke / 2)
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(Color.White.copy(alpha = 0.18f), -90f, 360f, false, origin, arcSize, style = Stroke(stroke))
                    drawArc(Mint, -90f, fraction * 360f, false, origin, arcSize, style = Stroke(stroke))
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.19f))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryValue("Tổng chi ghi nhận", money(recorded), Modifier.weight(1f))
                SummaryValue("Dành tiết kiệm", money(ledger.budget.plannedSavings), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SummaryValue(label: String, value: String, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = Mint, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = Color.White, style = MaterialTheme.typography.titleMedium)
    }
}
