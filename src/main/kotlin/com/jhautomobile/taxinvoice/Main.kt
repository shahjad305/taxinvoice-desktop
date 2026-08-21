package com.jhautomobile.taxinvoice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.jhautomobile.taxinvoice.core.ActivationStore
import com.jhautomobile.taxinvoice.data.AppState
import com.jhautomobile.taxinvoice.ui.ActivationScreen
import com.jhautomobile.taxinvoice.ui.CreateInvoiceScreen
import com.jhautomobile.taxinvoice.ui.HomeScreen
import com.jhautomobile.taxinvoice.ui.InvoiceDetailScreen
import com.jhautomobile.taxinvoice.ui.ManageBillToScreen
import com.jhautomobile.taxinvoice.ui.ManageItemsScreen
import com.jhautomobile.taxinvoice.ui.SettingsScreen
import com.jhautomobile.taxinvoice.ui.TaxInvoiceTheme

private sealed interface Screen {
    data object Home : Screen
    data object Create : Screen
    data class Detail(val id: Long) : Screen
    data object Settings : Screen
    data object Items : Screen
    data object BillTo : Screen
}

fun main() = application {
    val state = remember { AppState.load() }
    val windowState = rememberWindowState(size = DpSize(1100.dp, 780.dp))
    Window(
        onCloseRequest = ::exitApplication,
        title = "Tax Invoice",
        state = windowState
    ) {
        TaxInvoiceTheme { App(state) }
    }
}

@Composable
private fun App(state: AppState) {
    // 1) Activation gate
    var activated by remember { mutableStateOf(ActivationStore().isActivated()) }
    if (!activated) {
        ActivationScreen(onActivated = { activated = true })
        return
    }

    // 2) First-run workshop setup
    var setupDone by remember { mutableStateOf(state.profile?.isComplete == true) }
    if (!setupDone) {
        SettingsScreen(state, isFirstRun = true, onDone = { setupDone = true }, onBack = {})
        return
    }

    // 3) Main app with a simple back stack
    val backStack = remember { mutableStateListOf<Screen>(Screen.Home) }
    fun push(s: Screen) { backStack.add(s) }
    fun pop() { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }

    when (val current = backStack.last()) {
        Screen.Home -> HomeScreen(
            state,
            onCreate = { push(Screen.Create) },
            onOpen = { id -> push(Screen.Detail(id)) },
            onSettings = { push(Screen.Settings) },
            onManageItems = { push(Screen.Items) },
            onManageBillTo = { push(Screen.BillTo) },
        )
        Screen.Create -> CreateInvoiceScreen(
            state,
            onBack = { pop() },
            onSaved = { id ->
                pop()                       // drop Create
                push(Screen.Detail(id))     // open the new invoice to add items
            },
        )
        is Screen.Detail -> InvoiceDetailScreen(state, current.id, onBack = { pop() })
        Screen.Settings -> SettingsScreen(state, isFirstRun = false, onDone = { pop() }, onBack = { pop() })
        Screen.Items -> ManageItemsScreen(state, onBack = { pop() })
        Screen.BillTo -> ManageBillToScreen(state, onBack = { pop() })
    }
}
