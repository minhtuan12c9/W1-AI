package vn.so.chitieu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import vn.so.chitieu.demo.LedgerViewModel
import vn.so.chitieu.screens.budget.BudgetScreen
import vn.so.chitieu.screens.budgeteditor.BudgetEditorScreen
import vn.so.chitieu.screens.daily.DailyScreen
import vn.so.chitieu.screens.dashboard.DashboardScreen
import vn.so.chitieu.screens.onboarding.OnboardingScreen
import vn.so.chitieu.screens.pending.PendingScreen
import vn.so.chitieu.screens.settings.SettingsScreen
import vn.so.chitieu.screens.transactioneditor.TransactionEditorScreen
import vn.so.chitieu.screens.transactions.TransactionsScreen
import vn.so.chitieu.ui.*

class MainActivity : ComponentActivity() {
    private val model: LedgerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(Cream.toArgb(), Cream.toArgb()))
        setContent { LedgerTheme { LedgerApp(model) } }
    }
}

private enum class Screen(val label: String? = null, val icon: ImageVector? = null) {
    Dashboard("Tổng quan", Icons.Default.Home),
    Transactions("Giao dịch", Icons.AutoMirrored.Filled.List),
    Budget("Ngân sách", Icons.Default.DateRange),
    Settings("Cài đặt", Icons.Default.Settings),
    TransactionEditor, Pending, BudgetEditor, Daily, Onboarding,
}

private val ScreenStackSaver = listSaver<List<Screen>, String>(
    save = { screens -> screens.map { it.name } },
    restore = { names -> names.map { Screen.valueOf(it) } },
)

@Composable
private fun LedgerApp(model: LedgerViewModel) {
    val ledger = model.ledger
    var stack by rememberSaveable(stateSaver = ScreenStackSaver) { mutableStateOf(listOf(Screen.Dashboard)) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    val screen = stack.last()
    val snackbars = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun go(next: Screen) { stack = stack + next }
    fun back() { if (stack.size > 1) stack = stack.dropLast(1) }
    fun selectTab(tab: Screen) {
        stack = if (tab == Screen.Dashboard) listOf(tab) else listOf(Screen.Dashboard, tab)
    }
    fun openEditor(id: Long? = null) {
        editingId = id
        go(Screen.TransactionEditor)
    }
    fun message(text: String) {
        scope.launch {
            snackbars.currentSnackbarData?.dismiss()
            snackbars.showSnackbar(text)
        }
    }

    BackHandler(stack.size > 1) { back() }
    Scaffold(
        containerColor = Cream,
        snackbarHost = { SnackbarHost(snackbars) },
        bottomBar = {
            if (screen.label != null) {
                NavigationBar(containerColor = Paper, tonalElevation = 0.dp) {
                    Screen.entries.filter { it.label != null }.forEach { tab ->
                        val label = requireNotNull(tab.label)
                        NavigationBarItem(
                            selected = screen == tab,
                            onClick = { if (screen != tab) selectTab(tab) },
                            label = { Text(label, maxLines = 1) },
                            icon = { Icon(requireNotNull(tab.icon), null) },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = Sage, selectedIconColor = Green),
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (screen == Screen.Dashboard || screen == Screen.Transactions) {
                FloatingActionButton(onClick = { openEditor() }, containerColor = Green, contentColor = Paper) {
                    Icon(Icons.Default.Add, "Thêm giao dịch")
                }
            }
        },
    ) { padding ->
        Crossfade(screen, modifier = Modifier.fillMaxSize().padding(padding).imePadding(),
            animationSpec = tween(200), label = "Chuyển màn hình") { destination ->
            when (destination) {
                Screen.Dashboard -> DashboardScreen(ledger, { go(Screen.Pending) }, { go(Screen.Daily) },
                    { selectTab(Screen.Budget) }, { selectTab(Screen.Transactions) })
                Screen.Transactions -> TransactionsScreen(ledger, { openEditor(it) }, { go(Screen.Pending) })
                Screen.Budget -> BudgetScreen(ledger, { go(Screen.BudgetEditor) }, { go(Screen.Daily) })
                Screen.BudgetEditor -> BudgetEditorScreen(ledger.budget, ::back) {
                    model.setBudget(it)
                    back()
                    message("Đã lưu ngân sách.")
                }
                Screen.Pending -> PendingScreen(ledger.pending, ::back) { id, category ->
                    model.classify(id, category)
                    message("Đã phân loại vào ${category.title}.")
                }
                Screen.Daily -> DailyScreen(ledger, ::back, model::setPlan)
                Screen.TransactionEditor -> TransactionEditorScreen(
                    ledger.entries.firstOrNull { it.id == editingId }, ledger.reviewDate, ::back,
                    onSave = { model.saveEntry(it); back(); message("Đã lưu giao dịch.") },
                    onDelete = { model.removeEntry(it); back(); message("Đã xóa giao dịch.") },
                )
                Screen.Settings -> SettingsScreen(
                    ledger, { go(Screen.Onboarding) }, { go(Screen.Daily) }, model::setReminder,
                    model::setReminderTime, model::setLockScreenPrivacy, model::restoreSample, model::clearEntries, ::message,
                )
                Screen.Onboarding -> OnboardingScreen(::back,
                    onTrySample = { model.addSampleNotification(); go(Screen.Pending) },
                    onManual = { openEditor() },
                )
            }
        }
    }
}
