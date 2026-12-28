package vn.so.chitieu.screens.pending

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import vn.so.chitieu.demo.*
import vn.so.chitieu.ui.*

@Composable
fun PendingScreen(entries: List<Entry>, onBack: () -> Unit, onChoose: (Long, Category) -> Unit) {
    var choosingId by rememberSaveable { mutableStateOf<Long?>(null) }
    Page {
        PageTitle("Chờ phân loại", "Chọn mục đích cho các khoản đã được ghi nhận.", onBack)
        Column(Modifier.fillMaxWidth().animateContentSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (entries.isEmpty()) EmptyPanel("Đã phân loại hết", "Giao dịch mới sẽ hiện ở đây khi cần bạn xác nhận.")
            entries.forEach { entry ->
                PendingCard(entry, onChoose) { choosingId = entry.id }
            }
        }
    }
    val choosing = entries.firstOrNull { it.id == choosingId }
    if (choosing != null) {
        CategoryDialog(choosing.amount, onDismiss = { choosingId = null }) { category ->
            onChoose(choosing.id, category)
            choosingId = null
        }
    }
}

@Composable
private fun PendingCard(entry: Entry, onChoose: (Long, Category) -> Unit, onOther: () -> Unit) {
    Panel {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(Icons.Default.Notifications, Peach, Copper)
            Column {
                Text("${fullDate(entry.date)} · Mẫu thông báo", color = Muted)
                Text("Bạn vừa thanh toán", style = MaterialTheme.typography.titleMedium)
            }
        }
        Text(money(entry.amount), style = MaterialTheme.typography.headlineMedium)
        Text("Khoản này dành cho việc gì?", color = Muted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton({ onChoose(entry.id, Category.Food) }, Modifier.weight(1f)) { Text("Ăn uống") }
            OutlinedButton({ onChoose(entry.id, Category.Shopping) }, Modifier.weight(1f)) { Text("Mua sắm") }
        }
        TextButton(onClick = onOther) { Text("Khác…") }
    }
}

@Composable
private fun CategoryDialog(amount: Long, onDismiss: () -> Unit, onSelect: (Category) -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = CardShape, color = Paper) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Chọn danh mục", style = MaterialTheme.typography.titleLarge)
                Text("Khoản thanh toán ${money(amount)}", color = Muted)
                Column(Modifier.weight(1f, fill = false).heightIn(max = 340.dp).verticalScroll(rememberScrollState())) {
                    SpendingGroup.entries.forEach { group ->
                        Text(group.title, Modifier.padding(top = 12.dp, bottom = 4.dp), style = MaterialTheme.typography.labelLarge, color = Green)
                        ExpenseCategories.filter { it.group == group }.forEach { category ->
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { onSelect(category) }.padding(horizontal = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(category.title, Modifier.weight(1f))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(16.dp), tint = Green)
                            }
                        }
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("Để sau") }
            }
        }
    }
}
