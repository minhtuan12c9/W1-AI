package vn.so.chitieu.screens.transactioneditor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.so.chitieu.demo.*
import vn.so.chitieu.ui.*
import java.time.LocalDate

@Composable
fun TransactionEditorScreen(
    entry: Entry?, defaultDate: LocalDate, onBack: () -> Unit, onSave: (Entry) -> Unit, onDelete: (Long) -> Unit,
) {
    var amountText by rememberSaveable(entry?.id) { mutableStateOf(entry?.amount?.toString().orEmpty()) }
    var note by rememberSaveable(entry?.id) { mutableStateOf(entry?.note.orEmpty()) }
    var dateText by rememberSaveable(entry?.id) { mutableStateOf((entry?.date ?: defaultDate).toString()) }
    var kind by rememberSaveable(entry?.id) { mutableStateOf(entry?.kind ?: EntryKind.Expense) }
    var selected by rememberSaveable(entry?.id) { mutableStateOf(entry?.category?.takeIf { it.group != null }) }
    var fundedGroup by rememberSaveable(entry?.id) { mutableStateOf(entry?.fundedGroup) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val amount = amountText.toLongOrNull() ?: 0L
    val category = when (kind) {
        EntryKind.Expense -> selected
        EntryKind.Income -> Category.Income
        EntryKind.Transfer -> Category.Transfer
    }

    Page {
        PageTitle(if (entry == null) "Thêm giao dịch" else "Sửa giao dịch", onBack = onBack)
        Panel {
            Text("Loại giao dịch", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EntryKind.entries.toList()) { item ->
                    FilterChip(kind == item, { kind = item }, label = { Text(item.title) })
                }
            }
            MoneyField("Số tiền", amountText, { amountText = it }, error = attempted && amount == 0L)
            if (attempted && amount == 0L) Text("Nhập số tiền lớn hơn 0 đ.", color = MaterialTheme.colorScheme.error)
            DateField("Ngày giao dịch", LocalDate.parse(dateText)) { dateText = it.toString() }
            OutlinedTextField(note, { note = it.take(140) }, Modifier.fillMaxWidth(), label = { Text("Ghi chú") }, minLines = 2)
        }
        if (kind == EntryKind.Expense) {
            Panel {
                Text("Danh mục", style = MaterialTheme.typography.titleLarge)
                SpendingGroup.entries.forEach { group ->
                    Text(group.title, color = Muted)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(ExpenseCategories.filter { it.group == group }) { item ->
                            FilterChip(selected == item, { selected = item }, label = { Text(item.title) })
                        }
                    }
                }
                if (attempted && category == null) Text("Chọn danh mục cho khoản chi.", color = MaterialTheme.colorScheme.error)
            }
        }
        if (kind == EntryKind.Income) {
            Panel {
                Text("Cộng tiền vào nhóm", style = MaterialTheme.typography.titleLarge)
                SpendingGroup.entries.forEach { group ->
                    FilterChip(fundedGroup == group, { fundedGroup = group }, label = { Text(group.title) })
                }
                FilterChip(fundedGroup == null, { fundedGroup = null }, label = { Text("Chưa phân bổ") })
            }
        }
        Button(
            onClick = {
                attempted = true
                if (amount > 0 && category != null) {
                    onSave(Entry(entry?.id ?: 0L, amount, note.trim(), LocalDate.parse(dateText), category,
                        kind, entry?.fromDemoNotification ?: false, if (kind == EntryKind.Income) fundedGroup else null))
                }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        ) { Text("Lưu giao dịch") }
        if (entry != null) {
            TextButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Xóa giao dịch", color = MaterialTheme.colorScheme.error)
            }
        }
    }
    if (entry != null && confirmDelete) {
        AlertDialog(onDismissRequest = { confirmDelete = false }, title = { Text("Xóa giao dịch?") },
            text = { Text("Các số liệu của kỳ sẽ được cập nhật sau khi xóa.") },
            confirmButton = { TextButton(onClick = { onDelete(entry.id) }) { Text("Xóa") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Giữ lại") } })
    }
}
