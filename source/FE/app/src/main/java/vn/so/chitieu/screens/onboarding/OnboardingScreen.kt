package vn.so.chitieu.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import vn.so.chitieu.ui.*

@Composable
fun OnboardingScreen(
    onBack: () -> Unit, showFixture: Boolean, onListenerSettings: () -> Unit,
    onAllowPrompts: () -> Unit, onTrySample: () -> Unit, onManual: () -> Unit,
    tpBankEnabled: Boolean, onTpBankEnabled: (Boolean) -> Unit,
) {
    Page {
        PageTitle("Thiết lập theo dõi", "Chọn cách bạn muốn ghi lại các khoản chi.", onBack)
        Panel(color = Sage) {
            RoundIcon(Icons.Default.Notifications, Mint)
            Text("Ghi nhận từ thông báo", style = MaterialTheme.typography.titleLarge)
            if (showFixture) Text("Android yêu cầu quyền đọc thông báo. TPBank chỉ được xử lý từ khi bạn bật nguồn bên dưới.")
            else Text("Bạn có thể thêm giao dịch bằng cách nhập thủ công.")
        }
        if (showFixture) {
            Panel {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("TPBank Mobile", style = MaterialTheme.typography.titleMedium)
                        Text("Nhận diện khoản chuyển đi để bạn chọn danh mục.", color = Muted)
                    }
                    Switch(checked = tpBankEnabled, onCheckedChange = onTpBankEnabled,
                        modifier = Modifier.semantics { contentDescription = "Theo dõi TPBank Mobile" })
                }
            }
        }
        Panel {
            if (showFixture) {
                ActionRow(Icons.Default.Info, "Bật quyền đọc thông báo", "Mở cài đặt Android cho Sổ Chi Tiêu", onListenerSettings)
                ActionRow(Icons.Default.Notifications, "Cho phép nhắc phân loại", "Hiện nút chọn nhanh trên thông báo Android", onAllowPrompts)
                ActionRow(Icons.Default.Info, "Thử giao dịch 25.000 đ", "Mở ứng dụng Nguồn giao dịch mẫu", onTrySample)
                HorizontalDivider()
            }
            ActionRow(Icons.Default.Add, "Nhập thủ công", "Mở form thêm giao dịch", onManual)
        }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Để sau") }
    }
}
