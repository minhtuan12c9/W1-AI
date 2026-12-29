package vn.so.chitieu.notifications

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import vn.so.chitieu.MainActivity
import vn.so.chitieu.R
import vn.so.chitieu.bank.TpBankTransferParser
import vn.so.chitieu.demo.Category
import vn.so.chitieu.demo.Entry
import vn.so.chitieu.demo.SampleDay
import vn.so.chitieu.demo.money
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

class FixtureListener : NotificationListenerService() {
    override fun onListenerConnected() {
        activeNotifications?.forEach(::onNotificationPosted)
    }

    override fun onListenerDisconnected() {
        FixtureNotifications.reconnectListener(this)
    }

    override fun onNotificationPosted(posted: StatusBarNotification) {
        when (posted.packageName) {
            FixtureNotifications.SourcePackage -> receiveFixture(posted)
            FixtureNotifications.TpBankPackage -> receiveTpBank(posted)
        }
    }

    private fun receiveFixture(posted: StatusBarNotification) {
        if (posted.notification.channelId != "fixture-transfers") return
        if (packageManager.checkSignatures(packageName, posted.packageName) != PackageManager.SIGNATURE_MATCH) return
        val extras = posted.notification.extras
        if (extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() != "Giao dịch giả lập" ||
            extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() != "Thanh toán thành công 25.000 đ") return
        val reference = extras.getString("vn.so.chitieu.fixture.REFERENCE") ?: return
        if (runCatching { UUID.fromString(reference).toString() }.getOrNull() != reference || posted.tag != reference) return
        val pending = Entry(0L, 25_000, "Thanh toán giả lập", SampleDay, null, fromDemoNotification = true)
        val entry = FixtureEntries(this).receive(reference, pending) ?: return
        // Only dismiss the allowlisted synthetic source. Never touch bank notifications.
        cancelNotification(posted.key)
        showPrompt(entry)
    }

    private fun receiveTpBank(posted: StatusBarNotification) {
        val entries = FixtureEntries(this)
        val enabledSince = entries.preferences.getLong(FixtureNotifications.TpBankEnabledSince, 0L)
        if (enabledSince <= 0L || posted.postTime < enabledSince) return
        val notification = posted.notification
        if (notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val extras = notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val transaction = sequenceOf(
            extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString(),
            extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)?.joinToString("\n"),
            extras.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
        ).filterNotNull().distinct().firstNotNullOfOrNull { TpBankTransferParser.parse(it, title) } ?: return

        val dedupKey = MessageDigest.getInstance("SHA-256")
            .digest("tpbank:${transaction.reference}".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        val date = Instant.ofEpochMilli(posted.postTime).atZone(ZoneId.systemDefault()).toLocalDate()
        val pending = Entry(0L, transaction.amount, "Chuyển khoản TPBank", date, null)
        val entry = entries.receive("tpbank:$dedupKey", pending) ?: return
        showPrompt(entry)
    }

    @SuppressLint("MissingPermission") // The manager check includes POST_NOTIFICATIONS on Android 13+.
    private fun showPrompt(entry: Entry) {
        val manager = getSystemService(NotificationManager::class.java)
        if (!manager.areNotificationsEnabled()) return
        manager.createNotificationChannel(NotificationChannel(PromptChannel, "Chọn nhanh danh mục", NotificationManager.IMPORTANCE_HIGH))
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java)
            .setAction(FixtureNotifications.OpenPending)
            .setData(link(entry.id, "open"))
            .putExtra(FixtureNotifications.EntryId, entry.id)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val label = if (entry.fromDemoNotification) "thanh toán" else "chuyển khoản qua TPBank"
        val source = if (entry.fromDemoNotification) " · Giả lập" else ""
        val prompt = Notification.Builder(this, PromptChannel)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("Bạn vừa $label ${money(entry.amount)}")
            .setContentText("Khoản này dành cho việc gì?$source")
            .setCategory(Notification.CATEGORY_REMINDER)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setContentIntent(open)
            .addAction(choice(entry.id, Category.Food))
            .addAction(choice(entry.id, Category.Shopping))
            .addAction(Notification.Action.Builder(null, "Khác…", open).build())
            .build()
        manager.notify(entry.id.toString(), FixtureNotifications.PromptId, prompt)
    }

    private fun choice(id: Long, category: Category): Notification.Action {
        val intent = Intent(this, QuickCategoryReceiver::class.java)
            .setAction(QuickCategory)
            .setData(link(id, category.name))
            .putExtra(FixtureNotifications.EntryId, id)
            .putExtra(CategoryKey, category.name)
        val action = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return Notification.Action.Builder(null, category.title, action).build()
    }
}

class QuickCategoryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != QuickCategory) return
        val id = intent.getLongExtra(FixtureNotifications.EntryId, 0L)
        val category = when (intent.getStringExtra(CategoryKey)) {
            Category.Food.name -> Category.Food
            Category.Shopping.name -> Category.Shopping
            else -> return
        }
        if (id < 0 && FixtureEntries(context).classify(id, category)) FixtureNotifications.cancel(context, id)
    }
}

private fun link(id: Long, action: String): Uri = Uri.parse("sochitieu-fixture://entry/$id/$action")
private const val PromptChannel = "fixture-quick-category"
private const val QuickCategory = "vn.so.chitieu.action.QUICK_FIXTURE_CATEGORY"
private const val CategoryKey = "category"
