package vn.so.chitieu.notifications

import android.app.NotificationManager
import android.app.NotificationChannel
import android.content.ComponentName
import android.content.Context
import android.service.notification.NotificationListenerService
import androidx.core.app.NotificationManagerCompat

internal object FixtureNotifications {
    const val SourcePackage = "vn.so.chitieu.fixture"
    const val SourceActivity = "$SourcePackage.FixtureActivity"
    const val OpenPending = "vn.so.chitieu.action.OPEN_FIXTURE_PENDING"
    const val EntryId = "vn.so.chitieu.extra.FIXTURE_ENTRY_ID"
    const val PromptId = 1
    const val TpBankPackage = "com.tpb.mb.gprsandroid"
    const val PromptChannel = "fixture-quick-category"

    fun ensureChannel(context: Context) {
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(PromptChannel, "Chọn nhanh danh mục", NotificationManager.IMPORTANCE_HIGH),
        )
    }

    fun reconnectListener(context: Context) {
        if (context.packageName !in NotificationManagerCompat.getEnabledListenerPackages(context)) return
        val listener = ComponentName(context, "$SourcePackageName.FixtureListener")
        NotificationListenerService.requestRebind(listener)
    }

    fun cancel(context: Context, id: Long) {
        context.getSystemService(NotificationManager::class.java).cancel(id.toString(), PromptId)
    }

    private const val SourcePackageName = "vn.so.chitieu.notifications"
}
