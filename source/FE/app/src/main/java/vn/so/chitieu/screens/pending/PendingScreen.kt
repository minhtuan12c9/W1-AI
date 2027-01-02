package vn.so.chitieu.screens.pending

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import vn.so.chitieu.demo.*
import vn.so.chitieu.ui.*

@Composable
fun PendingScreen(
    entries: List<Entry>, onBack: () -> Unit, initialEntryId: Long?,
    onChoose: (Long, Category) -> Unit, onAllocate: (Long, SpendingGroup) -> Unit,
) {
    var choosingId by rememberSaveable { mutableStateOf<Long?>(null) }
    LaunchedEffect(initialEntryId) { if (initialEntryId != null) choosingId = initialEntryId }
    Page {
        PageTitle("Chờ phân loại", "Chọn mục đích cho các khoản đã được ghi nhận.", onBack)
        Column(Modifier.fillMaxWidth().animateContentSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (entries.isEmpty()) EmptyPanel("Đã phân loại hết", "Giao dịch mới sẽ hiện ở đây khi cần bạn xác nhận.")
            entries.forEach { entry ->
                PendingCard(entry, onChoose, onAllocate) { choosingId = entry.id }
            }
        }
    }
    val choosing = entries.firstOrNull { it.id == choosingId }
    if (choosing?.kind == EntryKind.Income) {
        Dialog(onDismissRequest = { choosingId = null }) {
            Surface(shape = CardShape, color = Paper) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Chọn nhóm nhận tiền", style = MaterialTheme.typography.titleLarge)
                    Text("Cộng ${money(choosing.amount)} vào nhóm chi tiêu nào?", color = Muted)
                    IncomeButtons { group ->
                        onAllocate(choosing.id, group)
                        choosingId = null
                    }
                    TextButton({ choosingId = null }, Modifier.align(Alignment.End)) { Text("Để sau") }
                }
            }
        }
    } else if (choosing != null) {
        CategoryDialog(choosing.amount, onDismiss = { choosingId = null }) { category ->
            onChoose(choosing.id, category)
            choosingId = null
        }
    }
}

@Composable
private fun PendingCard(entry: Entry, onChoose: (Long, Category) -> Unit, onAllocate: (Long, SpendingGroup) -> Unit, onOther: () -> Unit) {
    val incoming = entry.kind == EntryKind.Income
    Panel {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(Icons.Default.Notifications, Peach, Copper)
            Column {
                val source = if (entry.fromDemoNotification) "Mẫu thông báo" else "TPBank Mobile"
                Text("${fullDate(entry.date)} · $source", color = Muted)
                Text(if (incoming) "Bạn vừa nhận tiền" else "Bạn vừa thanh toán", style = MaterialTheme.typography.titleMedium)
            }
        }
        Text(if (incoming) signedMoney(entry.amount) else money(entry.amount), style = MaterialTheme.typography.headlineMedium)
        if (incoming) {
            Text("Bạn muốn cộng vào nhóm nào?", color = Muted)
            IncomeButtons { onAllocate(entry.id, it) }
        } else {
            Text("Khoản này dành cho việc gì?", color = Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton({ onChoose(entry.id, Category.Food) }, Modifier.weight(1f)) { Text("Ăn uống") }
                OutlinedButton({ onChoose(entry.id, Category.Shopping) }, Modifier.weight(1f)) { Text("Mua sắm") }
            }
            TextButton(onClick = onOther) { Text("Khác…") }
        }
    }
}

@Composable
private fun IncomeButtons(onSelect: (SpendingGroup) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CategoryButton(SpendingGroup.Essentials.title, Sage, Green, Modifier.fillMaxWidth()) { onSelect(SpendingGroup.Essentials) }
        CategoryButton(SpendingGroup.Personal.title, Peach, Copper, Modifier.fillMaxWidth()) { onSelect(SpendingGroup.Personal) }
    }
}

@Composable
private fun CategoryDialog(amount: Long, onDismiss: () -> Unit, onSelect: (Category) -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = CardShape, color = Paper) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Chọn danh mục", style = MaterialTheme.typography.titleLarge)
                Text("Khoản thanh toán ${money(amount)}", color = Muted)
                Column(
                    Modifier.weight(1f, fill = false).heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()).padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    SpendingGroup.entries.forEach { group ->
                        val personal = group == SpendingGroup.Personal
                        val background = if (personal) Peach else Sage
                        val foreground = if (personal) Copper else Green
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(group.title, style = MaterialTheme.typography.labelLarge, color = foreground)
                            ExpenseCategories.filter { it.group == group }.chunked(2).forEach { categories ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    categories.forEach { category ->
                                        CategoryButton(category.title, background, foreground, Modifier.weight(1f)) {
                                            onSelect(category)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("Để sau") }
            }
        }
    }
}

@Composable
private fun CategoryButton(
    title: String,
    background: Color,
    foreground: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val hovered by interactions.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 650f),
        label = "Nhấn nút danh mục",
    )
    val color by animateColorAsState(
        when {
            pressed -> lerp(background, foreground, 0.15f)
            hovered -> lerp(background, foreground, 0.08f)
            else -> background
        },
        animationSpec = tween(140),
        label = "Màu nút danh mục",
    )
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 52.dp).graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        interactionSource = interactions,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = foreground),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp),
    ) {
        Text(title, textAlign = TextAlign.Center)
    }
}
