package vn.so.chitieu.notifications

import android.annotation.SuppressLint
import android.app.Notification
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
import vn.so.chitieu.BuildConfig
import vn.so.chitieu.R
import vn.so.chitieu.bank.TpBankTransferParser
import vn.so.chitieu.bank.TpBankDirection
import vn.so.chitieu.demo.Category
import vn.so.chitieu.demo.Entry
import vn.so.chitieu.demo.EntryKind
import vn.so.chitieu.demo.SpendingGroup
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
            FixtureNotifications.SourcePackage -> if (BuildConfig.DEBUG) receiveFixture(posted)
            FixtureNotifications.TpBankPackage -> receiveTpBank(posted)
        }
    }

    private fun receiveFixture(posted: StatusBarNotification) {
        if (posted.notification.channelId != "fixture-transfers") return
        if (packageManager.checkSignatures(packageName, posted.packageName) != PackageManager.SIGNATURE_MATCH) return
        val extras = posted.notification.extras
        if (extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() != "Giao dịch giả lập") return
        val message = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val kind = when (message) {
            "Thanh toán thành công 25.000 đ" -> EntryKind.Expense
            "Đã nhận chuyển khoản 2.000 đ" -> EntryKind.Income
            else -> return
        }
        val reference = extras.getString("vn.so.chitieu.fixture.REFERENCE") ?: return
        if (runCatching { UUID.fromString(reference).toString() }.getOrNull() != reference || posted.tag != reference) return
        val incoming = kind == EntryKind.Income
        val store = LedgerStore(this)
        val pending = Entry(0L, if (incoming) 2_000 else 25_000,
            if (incoming) "Tiền vào giả lập" else "Thanh toán giả lập", store.read().reviewDate, null, kind, true)
        val entry = store.receive(reference, pending) ?: return
        // Only dismiss the allowlisted synthetic source. Never touch bank notifications.
        cancelNotification(posted.key)
        showPrompt(entry)
    }

    private fun receiveTpBank(posted: StatusBarNotification) {
        val entries = LedgerStore(this)
        val enabledSince = entries.tpBankEnabledSince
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
        val incoming = transaction.direction == TpBankDirection.Credit
        val pending = Entry(0L, transaction.amount, if (incoming) "Tiền vào TPBank" else "Chuyển khoản TPBank", date, null,
            if (incoming) EntryKind.Income else EntryKind.Expense)
        val entry = entries.receive("tpbank:$dedupKey", pending) ?: return
        showPrompt(entry)
    }

    @SuppressLint("MissingPermission") // The manager check includes POST_NOTIFICATIONS on Android 13+.
    private fun showPrompt(entry: Entry) {
        val manager = getSystemService(NotificationManager::class.java)
        if (!manager.areNotificationsEnabled()) return
        FixtureNotifications.ensureChannel(this)
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java)
            .setAction(FixtureNotifications.OpenPending)
            .setData(link(entry.id, "open"))
            .putExtra(FixtureNotifications.EntryId, entry.id)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val incoming = entry.kind == EntryKind.Income
        val label = when {
            incoming -> if (entry.fromDemoNotification) "nhận" else "nhận qua TPBank"
            entry.fromDemoNotification -> "thanh toán"
            else -> "chuyển khoản qua TPBank"
        }
        val source = if (entry.fromDemoNotification) " · Giả lập" else ""
        val question = if (incoming) "Bạn muốn cộng vào nhóm nào?" else "Khoản này dành cho việc gì?"
        val prompt = Notification.Builder(this, FixtureNotifications.PromptChannel)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("Bạn vừa $label ${money(entry.amount)}")
            .setContentText("$question$source")
            .setCategory(Notification.CATEGORY_REMINDER)
            .setVisibility(if (LedgerStore(this).hideOnLockScreen) Notification.VISIBILITY_PRIVATE else Notification.VISIBILITY_PUBLIC)
            .setContentIntent(open)
        if (incoming) {
            SpendingGroup.entries.forEach { group -> prompt.addAction(choice(entry.id, group.name, group.title, AllocateIncome)) }
        } else {
            listOf(Category.Food, Category.Shopping).forEach { category ->
                prompt.addAction(choice(entry.id, category.name, category.title, QuickCategory))
            }
            prompt.addAction(Notification.Action.Builder(null, "Khác…", open).build())
        }
        manager.notify(entry.id.toString(), FixtureNotifications.PromptId, prompt.build())
    }

    private fun choice(id: Long, key: String, title: String, actionName: String): Notification.Action {
        val intent = Intent(this, QuickCategoryReceiver::class.java)
            .setAction(actionName)
            .setData(link(id, key))
            .putExtra(FixtureNotifications.EntryId, id)
            .putExtra(CategoryKey, key)
        val action = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return Notification.Action.Builder(null, title, action).build()
    }
}

class QuickCategoryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(FixtureNotifications.EntryId, 0L)
        if (id >= 0L) return
        val choice = intent.getStringExtra(CategoryKey)
        val store = LedgerStore(context)
        val changed = when (intent.action) {
            QuickCategory -> listOf(Category.Food, Category.Shopping).firstOrNull { it.name == choice }
                ?.let { store.classify(id, it) }
            AllocateIncome -> SpendingGroup.entries.firstOrNull { it.name == choice }
                ?.let { store.allocateIncome(id, it) }
            else -> null
        }
        if (changed == true) FixtureNotifications.cancel(context, id)
    }
}

private fun link(id: Long, action: String): Uri = Uri.parse("sochitieu-fixture://entry/$id/$action")
private const val QuickCategory = "vn.so.chitieu.action.QUICK_FIXTURE_CATEGORY"
private const val AllocateIncome = "vn.so.chitieu.action.ALLOCATE_BANK_INCOME"
private const val CategoryKey = "category"
