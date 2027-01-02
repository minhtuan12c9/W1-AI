package vn.so.chitieu.ui

import android.app.DatePickerDialog
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import vn.so.chitieu.demo.*
import java.time.LocalDate

val Ink = Color(0xFF192D27)
val Forest = Color(0xFF173D34)
val Green = Color(0xFF215747)
val Moss = Color(0xFF52735A)
val Cream = Color(0xFFF7F6F0)
val Paper = Color(0xFFFFFEFA)
val Sage = Color(0xFFE6EEDD)
val Mint = Color(0xFFDDF2CD)
val Peach = Color(0xFFF7E8D7)
val Copper = Color(0xFF854A2A)
val Muted = Color(0xFF56665E)
val Border = Color(0xFFE0E4DA)
val CardShape = RoundedCornerShape(24.dp)

@Composable
fun LedgerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green, onPrimary = Color.White, primaryContainer = Sage,
            onPrimaryContainer = Forest, secondary = Copper, secondaryContainer = Peach,
            onSecondaryContainer = Copper, background = Cream, onBackground = Ink,
            surface = Paper, onSurface = Ink, surfaceVariant = Sage, onSurfaceVariant = Muted,
            outline = Color(0xFF79877E), outlineVariant = Border, error = Color(0xFFA33027),
        ),
        typography = Typography(
            headlineLarge = TextStyle(fontFamily = FontFamily.Serif, fontSize = 38.sp, lineHeight = 43.sp, letterSpacing = (-1).sp),
            headlineMedium = TextStyle(fontFamily = FontFamily.Serif, fontSize = 30.sp, lineHeight = 36.sp),
            titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
            titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
            bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
            bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
            labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
        ),
        shapes = Shapes(medium = RoundedCornerShape(16.dp), large = CardShape),
        content = content,
    )
}

@Composable
fun Page(bottomPadding: Dp = 16.dp, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 620.dp).fillMaxWidth().fillMaxHeight()
                .verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }
}

@Composable
fun PageTitle(title: String, caption: String? = null, onBack: (() -> Unit)? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (onBack != null) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(end = 12.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Quay lại")
            }
        }
        Text(title, style = MaterialTheme.typography.headlineLarge)
        if (caption != null) Text(caption, color = Muted)
    }
}

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    color: Color = Paper,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier.fillMaxWidth(), shape = CardShape, color = color, border = androidx.compose.foundation.BorderStroke(1.dp, Border)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun SectionTitle(title: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        if (action != null) TextButton(onClick = onAction) { Text(action) }
    }
}

@Composable
fun RoundIcon(icon: ImageVector, container: Color = Sage, foreground: Color = Green) {
    Box(Modifier.size(44.dp).clip(CircleShape).background(container), contentAlignment = Alignment.Center) {
        Icon(icon, null, Modifier.size(21.dp), tint = foreground)
    }
}

@Composable
fun ActionRow(icon: ImageVector, title: String, detail: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(11.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIcon(icon)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, color = Muted)
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(18.dp), tint = Green)
    }
}

@Composable
fun AmountLine(label: String, value: String, color: Color = Ink) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = Muted)
        Text(value, color = color, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun GroupBudgetCard(group: SpendingGroup, spent: Long, limit: Long, received: Long = 0L) {
    val personal = group == SpendingGroup.Personal
    val accent = if (personal) Copper else Moss
    val percent = if (limit == 0L) { if (spent > 0L) 1f else 0f } else (spent.toFloat() / limit).coerceIn(0f, 1f)
    var targetProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(percent) { targetProgress = percent }
    val progress by animateFloatAsState(targetProgress, tween(360), label = "Ngân sách đã dùng")
    val remaining = limit - spent
    Panel {
        Text(group.title, style = MaterialTheme.typography.titleMedium)
        Text(money(remaining), style = MaterialTheme.typography.headlineMedium, color = if (remaining < 0) MaterialTheme.colorScheme.error else Ink)
        LinearProgressIndicator(
            progress = { progress }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
            color = accent, trackColor = if (personal) Peach else Sage,
        )
        Text("Đã chi ${money(spent)} / ${money(limit)}", color = Muted)
        if (received > 0L) AmountLine("Đã cộng vào nhóm", signedMoney(received), Green)
    }
}

@Composable
fun EmptyPanel(title: String, detail: String) {
    Panel {
        RoundIcon(Icons.Default.Info)
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(detail, color = Muted)
    }
}

@Composable
fun MoneyField(label: String, value: String, onChange: (String) -> Unit, error: Boolean = false) {
    OutlinedTextField(
        value = value, onValueChange = { onChange(it.filter { char -> char in '0'..'9' }.take(12)) },
        modifier = Modifier.fillMaxWidth(), label = { Text(label) }, suffix = { Text("đ") },
        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), isError = error,
    )
}

@Composable
fun DateField(label: String, date: LocalDate, onChange: (LocalDate) -> Unit) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            DatePickerDialog(context, { _, year, month, day -> onChange(LocalDate.of(year, month + 1, day)) },
                date.year, date.monthValue - 1, date.dayOfMonth).show()
        },
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Icon(Icons.Default.DateRange, null, Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, Modifier.weight(1f))
        Text(fullDate(date))
    }
}
