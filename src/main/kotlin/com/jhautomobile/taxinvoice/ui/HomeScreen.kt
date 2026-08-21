package com.jhautomobile.taxinvoice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jhautomobile.taxinvoice.data.AppState
import com.jhautomobile.taxinvoice.data.Invoice
import com.jhautomobile.taxinvoice.util.Dates
import com.jhautomobile.taxinvoice.util.Money

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: AppState,
    onCreate: () -> Unit,
    onOpen: (Long) -> Unit,
    onSettings: () -> Unit,
    onManageItems: () -> Unit,
    onManageBillTo: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    val invoices = state.invoices.sortedByDescending { it.invoiceNo }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tax Invoices") },
                actions = {
                    IconButton(onClick = { menu = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text("Manage items") }, onClick = { menu = false; onManageItems() })
                        DropdownMenuItem(text = { Text("Manage Bill-To list") }, onClick = { menu = false; onManageBillTo() })
                        DropdownMenuItem(text = { Text("Settings") }, onClick = { menu = false; onSettings() })
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreate,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("New Invoice") }
            )
        }
    ) { pad ->
        if (invoices.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text("No invoices yet. Click \"New Invoice\" to create one.",
                    style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(pad)
            ) {
                items(invoices, key = { it.id }) { inv -> InvoiceRow(inv, onClick = { onOpen(inv.id) }) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InvoiceRow(inv: Invoice, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Invoice #${inv.invoiceNo}", fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium)
                Text(inv.customerName, style = MaterialTheme.typography.bodyMedium)
                Text(buildString {
                    if (inv.regNo.isNotBlank()) append(inv.regNo)
                    if (inv.vehicleModel.isNotBlank()) { if (isNotEmpty()) append("  •  "); append(inv.vehicleModel) }
                }, style = MaterialTheme.typography.bodySmall)
                Text(Dates.format(inv.dateMillis), style = MaterialTheme.typography.bodySmall)
            }
            Text("₹ ${Money.format(inv.grandTotal)}", fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium)
        }
    }
}
