package vn.so.chitieu.notifications

import android.content.Context
import vn.so.chitieu.BuildConfig
import vn.so.chitieu.demo.Budget
import vn.so.chitieu.demo.Category
import vn.so.chitieu.demo.DayPlan
import vn.so.chitieu.demo.DemoLedger
import vn.so.chitieu.demo.Entry
import vn.so.chitieu.demo.EntryKind
import vn.so.chitieu.demo.SpendingGroup
import org.json.JSONObject
import java.time.LocalDate

/** Persists ledger changes locally. The original file and notification keys are retained for upgrades. */
internal class LedgerStore(context: Context) {
    val preferences = context.getSharedPreferences("fixture-transfers", Context.MODE_PRIVATE)
    val tpBankEnabledSince: Long get() = preferences.getLong(TpBankSince, 0L)
    val hideOnLockScreen: Boolean get() = preferences.getBoolean("hide-on-lock-screen", true)
    fun needsSetup(): Boolean {
        if (!preferences.contains(SetupComplete)) {
            preferences.edit().putBoolean(SetupComplete, preferences.contains(TpBankSince)).apply()
        }
        return !preferences.getBoolean(SetupComplete, false)
    }

    fun read(): DemoLedger {
        val demoFirst = BuildConfig.DEBUG && !preferences.contains(TpBankSince)
        val showSamples = BuildConfig.DEBUG && preferences.getBoolean(ShowSamples, demoFirst)
        val sample = if (showSamples) DemoLedger() else DemoLedger(
            budget = Budget.currentMonth(), entries = emptyList(), plans = emptyMap(), showSampleData = false,
        )
        val saved = preferences.all
        val sampleEntries = sample.entries.filterNot { saved.containsKey("$Manual${it.id}") }
        val entries = saved.mapNotNull { (key, value) ->
            if ((key.startsWith(Event) || key.startsWith(Manual)) && value is String && value != Removed) decode(value) else null
        }.filter { (BuildConfig.DEBUG || !it.fromDemoNotification) && (showSamples || it.id !in 1L..99L) }
            .sortedBy { it.id }
        val plans = saved.mapNotNull { (key, value) ->
            if (!key.startsWith(Plan) || value !is String) return@mapNotNull null
            val json = JSONObject(value)
            LocalDate.parse(key.removePrefix(Plan)) to DayPlan(json.optionalLong("essentials"), json.optionalLong("personal"))
        }.toMap()
        return sample.copy(
            budget = preferences.getString(BudgetKey, null)?.let(::decodeBudget) ?: sample.budget,
            entries = sampleEntries + entries,
            plans = sample.plans + plans,
            reminderEnabled = preferences.getBoolean("reminder-enabled", false),
            reminderHour = preferences.getInt("reminder-hour", 23),
            reminderMinute = preferences.getInt("reminder-minute", 0),
            hideOnLockScreen = hideOnLockScreen,
        )
    }

    fun receive(reference: String, pending: Entry): Entry? {
        val key = Event + reference
        if (preferences.contains(key)) return null
        val id = preferences.getLong(Sequence, 0L) - 1L
        val entry = pending.copy(id = id)
        return entry.takeIf {
            preferences.edit().putLong(Sequence, id).putString(key, encode(entry)).commit()
        }
    }

    fun classify(id: Long, category: Category): Boolean {
        val pending = findPending(id, EntryKind.Expense) ?: return false
        if (category.group == null) return false
        return save(pending.copy(category = category))
    }

    fun allocateIncome(id: Long, group: SpendingGroup): Boolean {
        val pending = findPending(id, EntryKind.Income) ?: return false
        return save(pending.copy(category = Category.Income, fundedGroup = group))
    }

    fun save(entry: Entry): Boolean {
        val edit = preferences.edit()
        val stored = if (entry.id == 0L) {
            val id = preferences.getLong(ManualSequence, 99L) + 1L
            edit.putLong(ManualSequence, id)
            entry.copy(id = id)
        } else entry
        val key = if (stored.id < 0) keyFor(stored.id) ?: return false else Manual + stored.id
        return edit.putString(key, encode(stored)).commit()
    }

    fun remove(id: Long): Boolean {
        val key = if (id < 0) keyFor(id) ?: return false else Manual + id
        // Keep the reference so a replay cannot recreate a deleted entry.
        return preferences.edit().putString(key, Removed).commit()
    }

    fun completeSetup() { preferences.edit().putBoolean(SetupComplete, true).apply() }

    fun setTracking(enabled: Boolean) {
        if ((tpBankEnabledSince > 0L) == enabled) return
        val edit = preferences.edit().putLong(TpBankSince, if (enabled) System.currentTimeMillis() else 0L)
        if (enabled) edit.putBoolean(ShowSamples, false)
        edit.apply()
    }

    fun saveBudget(budget: Budget) {
        val json = JSONObject().put("available", budget.available).put("essentials", budget.essentials)
            .put("personal", budget.personal).put("start", budget.start.toString()).put("end", budget.end.toString())
        preferences.edit().putString(BudgetKey, json.toString()).apply()
    }

    fun savePlan(date: LocalDate, daily: DayPlan) {
        val json = JSONObject().put("essentials", daily.essentials).put("personal", daily.personal)
        preferences.edit().putString(Plan + date, json.toString()).apply()
    }

    fun setReminder(enabled: Boolean) { preferences.edit().putBoolean("reminder-enabled", enabled).apply() }

    fun setReminderTime(hour: Int, minute: Int) {
        preferences.edit().putInt("reminder-hour", hour).putInt("reminder-minute", minute).apply()
    }

    fun setLockScreenPrivacy(hidden: Boolean) { preferences.edit().putBoolean("hide-on-lock-screen", hidden).apply() }

    fun clearSamples() {
        val edit = preferences.edit().putBoolean(ShowSamples, false)
        preferences.all.forEach { (key, value) ->
            if (key.startsWith(Event) && value is String && value != Removed && decode(value).fromDemoNotification) {
                edit.putString(key, Removed)
            }
        }
        edit.apply()
    }

    fun showSamples() { preferences.edit().putBoolean(ShowSamples, true).apply() }

    private fun findPending(id: Long, kind: EntryKind): Entry? {
        val key = keyFor(id) ?: return null
        val value = preferences.getString(key, null) ?: return null
        return decode(value).takeIf { it.pending && it.kind == kind }
    }

    private fun keyFor(id: Long): String? = preferences.all.entries.firstOrNull { (key, value) ->
        key.startsWith(Event) && value is String && value != Removed && decode(value).id == id
    }?.key

    private fun encode(entry: Entry): String = JSONObject()
        .put("id", entry.id).put("amount", entry.amount).put("note", entry.note)
        .put("date", entry.date.toString()).put("category", entry.category?.name.orEmpty())
        .put("kind", entry.kind.name).put("fixture", entry.fromDemoNotification)
        .put("fundedGroup", entry.fundedGroup?.name.orEmpty()).toString()

    private fun decode(value: String): Entry = JSONObject(value).let { json ->
        Entry(json.getLong("id"), json.getLong("amount"), json.getString("note"), LocalDate.parse(json.getString("date")),
            Category.entries.firstOrNull { it.name == json.getString("category") },
            EntryKind.valueOf(json.getString("kind")), fromDemoNotification = json.optBoolean("fixture", true),
            fundedGroup = SpendingGroup.entries.firstOrNull { it.name == json.optString("fundedGroup") })
    }

    private fun decodeBudget(value: String): Budget = JSONObject(value).let { json ->
        Budget(json.getLong("available"), json.getLong("essentials"), json.getLong("personal"),
            LocalDate.parse(json.getString("start")), LocalDate.parse(json.getString("end")))
    }

    private fun JSONObject.optionalLong(key: String): Long? = if (isNull(key)) null else getLong(key)

    companion object {
        private const val Event = "event:"
        private const val Manual = "manual:"
        private const val Plan = "plan:"
        private const val Sequence = "sequence"
        private const val ManualSequence = "manual-sequence"
        private const val Removed = "removed"
        private const val BudgetKey = "budget-values"
        private const val TpBankSince = "tpbank-enabled-since"
        private const val SetupComplete = "notification-setup-complete"
        private const val ShowSamples = "show-samples"
    }
}
