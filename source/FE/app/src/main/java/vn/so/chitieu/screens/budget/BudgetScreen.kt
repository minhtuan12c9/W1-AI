package vn.so.chitieu.screens.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import vn.so.chitieu.demo.*
import vn.so.chitieu.ui.*

@Composable
fun BudgetScreen(ledger: DemoLedger, onEdit: () -> Unit, onDaily: () -> Unit) {
    val budget = ledger.budget
    Page {
        PageTitle("Ngân sách", "Kỳ ${ledger.periodLabel}")
        Panel(color = Sage) {
            Text("Tiền đầu kỳ", color = Green)
            Text(money(budget.available), style = MaterialTheme.typography.headlineLarge)
            AllocationBar(budget)
            AmountLine("Nhu cầu bắt buộc", money(budget.essentials))
            AmountLine("Chi tiêu cá nhân", money(budget.personal))
            HorizontalDivider()
            AmountLine("Tiết kiệm dự kiến", money(budget.plannedSavings), Green)
            OutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("Chỉnh ngân sách") }
        }
        SectionTitle("Theo dõi hạn mức")
        SpendingGroup.entries.forEach { group ->
            GroupBudgetCard(group, ledger.spent(group), ledger.fundedLimit(group), ledger.received(group))
        }
        Panel {
            ActionRow(Icons.Default.DateRange, "Theo dõi hằng ngày", "So sánh thực chi với dự kiến từng ngày", onDaily)
        }
    }
}

@Composable
private fun AllocationBar(budget: Budget) {
    Row(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(Paper)) {
        val segments = listOf(budget.essentials to Green, budget.personal to Copper, budget.plannedSavings to Color(0xFFB0C9A4))
        segments.filter { it.first > 0L }.forEach { (amount, tint) ->
            Box(Modifier.weight(amount.toFloat()).fillMaxHeight().background(tint))
        }
    }
}
