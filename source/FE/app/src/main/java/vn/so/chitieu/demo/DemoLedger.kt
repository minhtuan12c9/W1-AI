package vn.so.chitieu.demo

import android.app.Application
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import java.time.LocalDate
import vn.so.chitieu.notifications.FixtureNotifications
import vn.so.chitieu.notifications.LedgerStore

class LedgerViewModel(private val app: Application) : AndroidViewModel(app) {
    private val store = LedgerStore(app)
    var ledger by mutableStateOf(store.read())
        private set
    var tpBankEnabled by mutableStateOf(store.tpBankEnabledSince > 0L)
        private set
    var needsSetup by mutableStateOf(store.needsSetup())
        private set

    private val storeChanges = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        ledger = store.read()
        tpBankEnabled = store.tpBankEnabledSince > 0L
    }

    init { store.preferences.registerOnSharedPreferenceChangeListener(storeChanges) }

    override fun onCleared() {
        store.preferences.unregisterOnSharedPreferenceChangeListener(storeChanges)
        super.onCleared()
    }

    fun saveEntry(entry: Entry) {
        if (store.save(entry) && entry.id < 0L) FixtureNotifications.cancel(app, entry.id)
    }

    fun removeEntry(id: Long) {
        if (store.remove(id) && id < 0L) FixtureNotifications.cancel(app, id)
    }

    fun classify(id: Long, category: Category): Boolean = store.classify(id, category).also { saved ->
        if (saved) FixtureNotifications.cancel(app, id)
    }

    fun allocateIncome(id: Long, group: SpendingGroup): Boolean = store.allocateIncome(id, group).also { saved ->
        if (saved) FixtureNotifications.cancel(app, id)
    }

    fun finishSetup() {
        store.completeSetup()
        needsSetup = false
    }

    fun setBudget(budget: Budget) = store.saveBudget(budget)

    fun setPlan(date: LocalDate, plan: DayPlan) = store.savePlan(date, plan)

    fun setReminder(enabled: Boolean) = store.setReminder(enabled)

    fun setReminderTime(hour: Int, minute: Int) = store.setReminderTime(hour, minute)

    fun setLockScreenPrivacy(hidden: Boolean) = store.setLockScreenPrivacy(hidden)

    fun updateTpBankTracking(enabled: Boolean) = store.setTracking(enabled)

    fun clearEntries() {
        ledger.entries.filter { it.fromDemoNotification }.forEach { FixtureNotifications.cancel(app, it.id) }
        store.clearSamples()
    }

    fun restoreSample() = store.showSamples()
}
