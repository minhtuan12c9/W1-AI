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

data class NotificationSetupStatus(val canPost: Boolean = false, val canRead: Boolean = false)

@Composable
fun OnboardingScreen(
    onBack: () -> Unit, showFixture: Boolean, onListenerSettings: () -> Unit,
    onAllowPrompts: () -> Unit, onTrySample: () -> Unit, onManual: () -> Unit,
    tpBankEnabled: Boolean, onTpBankEnabled: (Boolean) -> Unit,
    firstRun: Boolean, status: NotificationSetupStatus, onBannerSettings: () -> Unit, onAppSettings: () -> Unit,
) {
    Page {
        PageTitle("Thiết lập theo dõi", "Cài đặt để nhận và phân loại giao dịch ngay trên điện thoại.", if (firstRun) null else onBack)
        Panel(color = Sage) {
            RoundIcon(Icons.Default.Notifications, Mint)
            Text("1. Bật quyền Android", style = MaterialTheme.typography.titleLarge)
            ActionRow(Icons.Default.Notifications, "Cho phép nhắc phân loại",
                if (status.canPost) "Đã cho phép gửi thông báo" else "Cho phép Sổ Chi Tiêu gửi thông báo", onAllowPrompts)
            ActionRow(Icons.Default.Info, "Bật quyền đọc thông báo",
                if (status.canRead) "Đã cấp quyền đọc" else "Chọn Sổ Chi Tiêu trong cài đặt Android", onListenerSettings)
            Text("Sổ Chi Tiêu chỉ xử lý thông báo ngân hàng từ nguồn bạn bật bên dưới.", color = Muted)
        }
        Panel {
            Text("2. Chọn nguồn ngân hàng", style = MaterialTheme.typography.titleLarge)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("TPBank Mobile", style = MaterialTheme.typography.titleMedium)
                    Text("Theo dõi khoản chi và tiền vào từ lúc bạn bật nguồn.", color = Muted)
                }
                Switch(checked = tpBankEnabled, onCheckedChange = onTpBankEnabled,
                    modifier = Modifier.semantics { contentDescription = "Theo dõi TPBank Mobile" })
            }
        }
        Panel {
            Text("3. Hiển thị khi app ở nền", style = MaterialTheme.typography.titleLarge)
            ActionRow(Icons.Default.Notifications, "Mở cài đặt thông báo nổi",
                "Bật banner cho kênh Chọn nhanh danh mục nếu máy có tùy chọn này", onBannerSettings)
            ActionRow(Icons.Default.Info, "Mở thông tin ứng dụng",
                "Kiểm tra cài đặt pin, chạy nền và tự khởi động theo hãng", onAppSettings)
            Text("Trên Vivo, mở đa nhiệm, bấm tên Sổ Chi Tiêu rồi chọn Khóa để giữ app khi bấm Dọn tất cả. Nếu đã Buộc dừng app, hãy mở lại trước khi theo dõi.", color = Muted)
        }
        if (firstRun) {
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Bắt đầu sử dụng") }
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.End)) { Text("Thiết lập sau") }
        } else {
            Panel {
                if (showFixture) {
                    ActionRow(Icons.Default.Info, "Thử giao dịch mẫu", "Mở ứng dụng Nguồn giao dịch mẫu", onTrySample)
                    HorizontalDivider()
                }
                ActionRow(Icons.Default.Add, "Nhập thủ công", "Mở form thêm giao dịch", onManual)
            }
        }
    }
}
