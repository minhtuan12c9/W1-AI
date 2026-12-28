package vn.so.chitieu.screens.budgeteditor

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.so.chitieu.demo.Budget
import vn.so.chitieu.demo.money
import vn.so.chitieu.ui.*
import java.time.LocalDate

@Composable
fun BudgetEditorScreen(budget: Budget, onBack: () -> Unit, onSave: (Budget) -> Unit) {
    var availableText by rememberSaveable { mutableStateOf(budget.available.toString()) }
    var essentialsText by rememberSaveable { mutableStateOf(budget.essentials.toString()) }
    var personalText by rememberSaveable { mutableStateOf(budget.personal.toString()) }
    var startText by rememberSaveable { mutableStateOf(budget.start.toString()) }
    var endText by rememberSaveable { mutableStateOf(budget.end.toString()) }

    val current = Budget(
        availableText.toLongOrNull() ?: 0L, essentialsText.toLongOrNull() ?: 0L, personalText.toLongOrNull() ?: 0L,
        LocalDate.parse(startText), LocalDate.parse(endText),
    )
    val complete = availableText.isNotEmpty() && essentialsText.isNotEmpty() && personalText.isNotEmpty()
    val invalidDates = current.end < current.start
    val overAllocated = complete && current.plannedSavings < 0
    Page {
        PageTitle("Chỉnh ngân sách", "Chọn kỳ và phân bổ số tiền bạn muốn chi.", onBack)
        Panel {
            DateField("Ngày bắt đầu", current.start) { startText = it.toString() }
            DateField("Ngày kết thúc", current.end) { endText = it.toString() }
            if (invalidDates) Text("Ngày kết thúc phải từ ngày bắt đầu trở đi.", color = MaterialTheme.colorScheme.error)
        }
        Panel {
            MoneyField("Tiền đầu kỳ", availableText, { availableText = it })
            MoneyField("Nhu cầu bắt buộc", essentialsText, { essentialsText = it }, overAllocated)
            MoneyField("Chi tiêu cá nhân", personalText, { personalText = it }, overAllocated)
            if (overAllocated) Text("Tổng hai hạn mức vượt số tiền đầu kỳ.", color = MaterialTheme.colorScheme.error)
        }
        Panel(color = Sage) {
            Text("Tiết kiệm dự kiến", color = Green)
            Text(if (complete && !overAllocated) money(current.plannedSavings) else "—", style = MaterialTheme.typography.headlineMedium)
        }
        Button(onClick = { onSave(current) }, enabled = complete && !invalidDates && !overAllocated,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Lưu ngân sách") }
    }
}
