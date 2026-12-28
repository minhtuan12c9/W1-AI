package vn.so.chitieu.demo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

val SampleDay: LocalDate = LocalDate.of(2026, 6, 24)

fun money(amount: Long): String = "${NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(amount)} đ"
fun signedMoney(amount: Long): String = if (amount > 0) "+${money(amount)}" else money(amount)
fun shortDate(date: LocalDate): String = date.format(DateTimeFormatter.ofPattern("dd/MM"))
fun fullDate(date: LocalDate): String = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

enum class SpendingGroup(val title: String) {
    Essentials("Nhu cầu bắt buộc"), Personal("Chi tiêu cá nhân")
}

enum class EntryKind(val title: String) {
    Expense("Khoản chi"), Income("Khoản thu"), Transfer("Chuyển nội bộ")
}

enum class Category(val title: String, val group: SpendingGroup? = null) {
    Food("Ăn uống", SpendingGroup.Essentials), Housing("Nhà ở", SpendingGroup.Essentials),
    Fuel("Xăng xe", SpendingGroup.Essentials), Internet("Internet", SpendingGroup.Essentials),
    Outing("Đi chơi", SpendingGroup.Personal), Shopping("Mua sắm", SpendingGroup.Personal),
    Coffee("Café", SpendingGroup.Personal), Entertainment("Giải trí", SpendingGroup.Personal),
    Other("Khác", SpendingGroup.Personal), Income("Thu nhập"), Transfer("Chuyển nội bộ")
}

val ExpenseCategories = Category.entries.filter { it.group != null }

data class Entry(
    val id: Long,
    val amount: Long,
    val note: String,
    val date: LocalDate,
    val category: Category?,
    val kind: EntryKind = EntryKind.Expense,
    val fromDemoNotification: Boolean = false,
) {
    val pending: Boolean get() = category == null && kind == EntryKind.Expense
    val title: String get() = note.ifBlank { category?.title ?: "Thanh toán qua ngân hàng" }
}

data class Budget(
    val available: Long = 6_000_000,
    val essentials: Long = 2_800_000,
    val personal: Long = 900_000,
    val start: LocalDate = LocalDate.of(2026, 6, 20),
    val end: LocalDate = LocalDate.of(2026, 7, 20),
) {
    val plannedSavings: Long get() = available - essentials - personal
    fun limit(group: SpendingGroup): Long = when (group) {
        SpendingGroup.Essentials -> essentials
        SpendingGroup.Personal -> personal
    }
    fun includes(date: LocalDate): Boolean = date >= start && date <= end
}

data class DayPlan(val essentials: Long?, val personal: Long?) {
    fun amount(group: SpendingGroup): Long? = when (group) {
        SpendingGroup.Essentials -> essentials
        SpendingGroup.Personal -> personal
    }
}

data class DemoLedger(
    val budget: Budget = Budget(),
    val entries: List<Entry> = sampleEntries(),
    val plans: Map<LocalDate, DayPlan> = (20..24).associate {
        LocalDate.of(2026, 6, it) to DayPlan(80_000, 30_000)
    },
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 23,
    val reminderMinute: Int = 0,
    val hideOnLockScreen: Boolean = true,
) {
    val pending: List<Entry> get() = entries.filter { it.pending }
    val periodLabel: String get() = "${shortDate(budget.start)} – ${shortDate(budget.end)}/${budget.end.year}"
    val reviewDate: LocalDate get() = SampleDay.coerceIn(budget.start, budget.end)

    fun inPeriodExpenses(): List<Entry> = entries.filter {
        budget.includes(it.date) && it.kind == EntryKind.Expense
    }

    fun spent(group: SpendingGroup, until: LocalDate = budget.end): Long = inPeriodExpenses()
        .filter { it.category?.group == group && it.date <= until }
        .sumOf { it.amount }

    fun daySpent(date: LocalDate, group: SpendingGroup): Long = inPeriodExpenses()
        .filter { it.date == date && it.category?.group == group }
        .sumOf { it.amount }

    fun remaining(until: LocalDate = budget.end): Long = SpendingGroup.entries.sumOf {
        budget.limit(it) - spent(it, until)
    }

    fun dayVariance(date: LocalDate, group: SpendingGroup): Long? =
        plans[date]?.amount(group)?.minus(daySpent(date, group))

    fun accumulatedVariance(until: LocalDate): Long? = plans.keys
        .filter { budget.includes(it) && it <= until }
        .flatMap { date -> SpendingGroup.entries.mapNotNull { dayVariance(date, it) } }
        .takeIf { it.isNotEmpty() }?.sum()
}

private fun sampleEntries(): List<Entry> {
    fun expense(id: Long, day: Int, amount: Long, category: Category, note: String) =
        Entry(id, amount, note, LocalDate.of(2026, 6, day), category)

    return listOf(
        Entry(90, 25_000, "", LocalDate.of(2026, 6, 25), null, fromDemoNotification = true),
        expense(13, 24, 80_000, Category.Fuel, "Đổ xăng"),
        expense(12, 24, 50_000, Category.Food, "Ăn trưa"),
        expense(11, 23, 29_000, Category.Coffee, "Café"),
        expense(10, 23, 17_000, Category.Shopping, "Mua đồ dùng"),
        expense(9, 23, 70_000, Category.Food, "Ăn uống"),
        expense(8, 22, 100_000, Category.Other, "Chi tiêu khác"),
        expense(7, 22, 17_000, Category.Coffee, "Café"),
        expense(6, 21, 40_000, Category.Coffee, "Café"),
        expense(5, 21, 377_000, Category.Shopping, "Mua sắm"),
        expense(4, 21, 60_000, Category.Food, "Ăn uống"),
        expense(3, 20, 35_000, Category.Entertainment, "Giải trí"),
        expense(2, 20, 29_000, Category.Coffee, "Café"),
        expense(1, 20, 76_000, Category.Food, "Ăn uống"),
    )
}

class LedgerViewModel : ViewModel() {
    var ledger by mutableStateOf(DemoLedger())
        private set
    private var nextId = 100L

    fun saveEntry(entry: Entry) {
        val entries = ledger.entries
        ledger = if (entry.id == 0L) {
            ledger.copy(entries = entries + entry.copy(id = nextId++))
        } else {
            ledger.copy(entries = entries.map { if (it.id == entry.id) entry else it })
        }
    }

    fun removeEntry(id: Long) {
        ledger = ledger.copy(entries = ledger.entries.filterNot { it.id == id })
    }

    fun classify(id: Long, category: Category) {
        val entry = ledger.pending.firstOrNull { it.id == id } ?: return
        saveEntry(entry.copy(category = category))
    }

    fun addSampleNotification() {
        saveEntry(Entry(0L, 25_000, "", ledger.reviewDate, null, fromDemoNotification = true))
    }

    fun setBudget(budget: Budget) { ledger = ledger.copy(budget = budget) }

    fun setPlan(date: LocalDate, plan: DayPlan) {
        ledger = ledger.copy(plans = ledger.plans + (date to plan))
    }

    fun setReminder(enabled: Boolean) { ledger = ledger.copy(reminderEnabled = enabled) }
    fun setReminderTime(hour: Int, minute: Int) {
        ledger = ledger.copy(reminderHour = hour, reminderMinute = minute)
    }

    fun setLockScreenPrivacy(hidden: Boolean) { ledger = ledger.copy(hideOnLockScreen = hidden) }
    fun clearEntries() { ledger = ledger.copy(entries = emptyList()) }
    fun restoreSample() { ledger = DemoLedger() }
}
