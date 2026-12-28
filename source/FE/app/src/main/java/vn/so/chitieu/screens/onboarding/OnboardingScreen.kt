package vn.so.chitieu.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.so.chitieu.ui.*

@Composable
fun OnboardingScreen(onBack: () -> Unit, onTrySample: () -> Unit, onManual: () -> Unit) {
    Page {
        PageTitle("Thiết lập theo dõi", "Chọn cách bạn muốn ghi lại các khoản chi.", onBack)
        Panel(color = Sage) {
            RoundIcon(Icons.Default.Notifications, Mint)
            Text("Ghi nhận từ thông báo", style = MaterialTheme.typography.titleLarge)
            Text("Khi được tích hợp, app sẽ xin quyền Android và chỉ xử lý các nguồn ngân hàng bạn bật.")
            Text("Bản xem thử đang dùng thông báo giả lập và chưa yêu cầu quyền Android.", color = Green)
        }
        Panel {
            ActionRow(Icons.Default.Info, "Thử giao dịch 25.000 đ", "Tạo một khoản mẫu để chọn danh mục", onTrySample)
            HorizontalDivider()
            ActionRow(Icons.Default.Add, "Nhập thủ công", "Mở form thêm giao dịch", onManual)
        }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Để sau") }
    }
}
