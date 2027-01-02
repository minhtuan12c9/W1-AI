package vn.so.chitieu.fixture

import android.Manifest
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.UUID

private const val Channel = "fixture-transfers"
private const val PermissionRequest = 1

class FixtureActivity : Activity() {
    private lateinit var status: TextView
    private var incoming = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        incoming = savedInstanceState?.getBoolean("incoming") ?: false
        val padding = (24 * resources.displayMetrics.density).toInt()
        status = TextView(this).apply { text = "Mở bảng thông báo sau khi gửi để chọn danh mục." }
        val title = TextView(this).apply { text = "Nguồn giao dịch mẫu"; textSize = 26f }
        val send = Button(this).apply {
            text = "Gửi thanh toán 25.000 đ"
            setOnClickListener { incoming = false; sendFixture() }
        }
        val receive = Button(this).apply {
            text = "Gửi mẫu tiền vào 2.000 đ"
            setOnClickListener { incoming = true; sendFixture() }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(padding, padding, padding, padding)
            addView(title)
            addView(send)
            addView(receive)
            addView(status)
        })
    }

    private fun sendFixture() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), PermissionRequest)
            return
        }
        val manager = getSystemService(NotificationManager::class.java)
        if (!manager.areNotificationsEnabled()) {
            status.text = "Bật thông báo cho Nguồn giao dịch mẫu trong Cài đặt Android."
            return
        }
        manager.createNotificationChannel(NotificationChannel(Channel, "Thanh toán mẫu", NotificationManager.IMPORTANCE_LOW))
        val reference = UUID.randomUUID().toString()
        val fixture = Notification.Builder(this, Channel)
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setContentTitle("Giao dịch giả lập")
            .setContentText(if (incoming) "Đã nhận chuyển khoản 2.000 đ" else "Thanh toán thành công 25.000 đ")
            .addExtras(Bundle().apply { putString("vn.so.chitieu.fixture.REFERENCE", reference) })
            .setTimeoutAfter(3_600_000L)
            .build()
        manager.notify(reference, 1, fixture)
        status.text = "Đã gửi mẫu ${if (incoming) "tiền vào 2.000 đ" else "thanh toán 25.000 đ"}. Kéo bảng thông báo xuống để thử trên Sổ Chi Tiêu."
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("incoming", incoming)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PermissionRequest) {
            if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) sendFixture()
            else status.text = "Cần quyền gửi thông báo để phát giao dịch mẫu."
        }
    }
}
