package vn.so.chitieu.screens.settings

import android.app.TimePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.so.chitieu.demo.*
import vn.so.chitieu.ui.*
import java.util.Locale

@Composable
fun SettingsScreen(
    ledger: DemoLedger,
    onOnboarding: () -> Unit,
    onDaily: () -> Unit,
    onReminder: (Boolean) -> Unit,
    onTime: (Int, Int) -> Unit,
    onPrivacy: (Boolean) -> Unit,
    onReset: () -> Unit,
    onClear: () -> Unit,
    onFeedback: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { writer ->
                            writer.write("\uFEFFNgày,Loại,Danh mục,Số tiền VND,Ghi chú\r\n")
                            ledger.entries.filterNot { it.pending }.sortedByDescending { it.date }.forEach { entry ->
                                val cells = listOf(entry.date.toString(), entry.kind.title, entry.category?.title.orEmpty(), entry.amount.toString(), entry.note)
                                writer.append(cells.joinToString(",", transform = ::csvCell)).append("\r\n")
                            }
                        } != null
                    } catch (_: java.io.IOException) {
                        false
                    } catch (_: SecurityException) {
                        false
                    }
                }
                onFeedback(if (saved) "Đã xuất dữ liệu mẫu." else "Không thể ghi tệp CSV.")
            }
        }
    }

    Page {
        PageTitle("Cài đặt", "Tùy chỉnh cách ghi nhận và nhắc chi tiêu.")
        SectionTitle("Theo dõi giao dịch")
        Panel {
            ActionRow(Icons.Default.Info, "Thiết lập theo dõi", "Xem luồng cấp quyền và thử giao dịch mẫu", onOnboarding)
        }
        SectionTitle("Nhắc tổng kết")
        Panel {
            SettingsSwitch("Tổng kết hằng ngày", "Bản FE xem trước cấu hình nhắc.", ledger.reminderEnabled, onReminder)
            HorizontalDivider()
            val time = String.format(Locale.US, "%02d:%02d", ledger.reminderHour, ledger.reminderMinute)
            ActionRow(Icons.Default.Notifications, "Giờ tổng kết · $time", "Chọn giờ theo giờ địa phương") {
                TimePickerDialog(context, { _, hour, minute -> onTime(hour, minute) }, ledger.reminderHour, ledger.reminderMinute, true).show()
            }
            ActionRow(Icons.Default.DateRange, "Xem trước tổng kết", "Mở báo cáo ngày từ dữ liệu mẫu", onDaily)
            HorizontalDivider()
            SettingsSwitch("Ẩn số tiền khi khóa màn hình", "Tùy chọn quyền riêng tư của bản FE.", ledger.hideOnLockScreen, onPrivacy)
        }
        SectionTitle("Dữ liệu mẫu")
        Panel {
            ActionRow(Icons.Default.Info, "Xuất CSV", "Lưu các giao dịch đã phân loại của phiên này") { export.launch("so-chi-tieu-mau.csv") }
            ActionRow(Icons.Default.Refresh, "Khôi phục dữ liệu mẫu", "Đưa số liệu và tùy chọn về bộ mẫu ban đầu") {
                onReset()
                onFeedback("Đã khôi phục dữ liệu mẫu.")
            }
            ActionRow(Icons.Default.Delete, "Xóa giao dịch mẫu", "Xóa các giao dịch đang hiển thị trong phiên") { confirmClear = true }
        }
    }
    if (confirmClear) {
        AlertDialog(onDismissRequest = { confirmClear = false }, title = { Text("Xóa các giao dịch mẫu?") },
            text = { Text("Bạn có thể nạp lại bộ mẫu từ Cài đặt.") },
            confirmButton = { TextButton(onClick = {
                onClear()
                confirmClear = false
                onFeedback("Đã xóa giao dịch trong phiên.")
            }) { Text("Xóa") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Hủy") } })
    }
}

@Composable
private fun SettingsSwitch(title: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, color = Muted)
        }
        Switch(checked, onChange, modifier = Modifier.semantics { contentDescription = title })
    }
}

private fun csvCell(value: String): String {
    val first = value.trimStart().firstOrNull()
    val safe = if (first != null && first in "=+-@") "'$value" else value
    return "\"${safe.replace("\"", "\"\"")}\""
}
