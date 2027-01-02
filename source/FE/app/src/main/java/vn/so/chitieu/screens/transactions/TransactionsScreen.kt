package vn.so.chitieu.screens.transactions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import vn.so.chitieu.demo.*
import vn.so.chitieu.ui.*

private enum class Filter(val label: String) {
    All("Tất cả"), Essentials("Bắt buộc"), Personal("Cá nhân"), Income("Khoản thu"), Transfer("Chuyển nội bộ");

    fun accepts(entry: Entry): Boolean = when (this) {
        All -> true
        Essentials -> entry.group == SpendingGroup.Essentials
        Personal -> entry.group == SpendingGroup.Personal
        Income -> entry.kind == EntryKind.Income
        Transfer -> entry.kind == EntryKind.Transfer
    }
}

@Composable
fun TransactionsScreen(ledger: DemoLedger, onEdit: (Long) -> Unit, onPending: () -> Unit) {
    var filter by rememberSaveable { mutableStateOf(Filter.All) }
    var query by rememberSaveable { mutableStateOf("") }
    val entries = ledger.entries.filter { entry ->
        !entry.pending && filter.accepts(entry) && (entry.title.contains(query.trim(), ignoreCase = true) ||
            entry.category?.title?.contains(query.trim(), ignoreCase = true) == true ||
            entry.fundedGroup?.title?.contains(query.trim(), ignoreCase = true) == true)
    }.sortedWith(compareByDescending<Entry> { it.date }.thenByDescending { it.id }).groupBy { it.date }

    Page(bottomPadding = 82.dp) {
        PageTitle("Giao dịch", "Xem và chỉnh sửa các khoản đã ghi.")
        if (ledger.pending.isNotEmpty()) {
            Panel(color = Peach) {
                ActionRow(Icons.Default.Notifications, "Chờ phân loại", "${ledger.pending.size} giao dịch", onPending)
            }
        }
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Tìm giao dịch") }, singleLine = true)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Filter.entries.toList()) { option ->
                FilterChip(selected = filter == option, onClick = { filter = option }, label = { Text(option.label) })
            }
        }
        if (entries.isEmpty()) EmptyPanel("Chưa có giao dịch phù hợp", "Đổi bộ lọc hoặc bấm dấu cộng để thêm khoản mới.")
        entries.forEach { (date, records) ->
            Text(fullDate(date), style = MaterialTheme.typography.labelLarge, color = Muted)
            Panel {
                records.forEachIndexed { index, entry ->
                    if (index > 0) HorizontalDivider()
                    EntryRow(entry) { onEdit(entry.id) }
                }
            }
        }
    }
}

@Composable
private fun EntryRow(entry: Entry, onClick: () -> Unit) {
    val personal = entry.group == SpendingGroup.Personal
    val amount = when (entry.kind) {
        EntryKind.Expense -> "−${money(entry.amount)}"
        EntryKind.Income -> "+${money(entry.amount)}"
        EntryKind.Transfer -> money(entry.amount)
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIcon(Icons.AutoMirrored.Filled.List, if (personal) Peach else Sage, if (personal) Copper else Green)
        Column(Modifier.weight(1f)) {
            Text(entry.title, style = MaterialTheme.typography.titleMedium)
            val label = entry.fundedGroup?.title ?: entry.category?.title
            if (label != null && label != entry.title) Text(label, color = Muted)
        }
        Text(amount, style = MaterialTheme.typography.labelLarge, color = if (entry.kind == EntryKind.Income) Green else Ink)
    }
}
