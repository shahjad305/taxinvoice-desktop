package com.jhautomobile.taxinvoice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.jhautomobile.taxinvoice.data.BillTo
import com.jhautomobile.taxinvoice.data.CatalogItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageItemsScreen(state: AppState, onBack: () -> Unit) {
    var editing by remember { mutableStateOf<CatalogItem?>(null) }
    var toDelete by remember { mutableStateOf<CatalogItem?>(null) }
    val items = state.catalog.sortedBy { it.description.lowercase() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Items") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = CatalogItem(description = "") }) {
                Icon(Icons.Filled.Add, contentDescription = "Add item")
            }
        }
    ) { pad ->
        LazyColumn(contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(pad)) {
            items(items, key = { it.id }) { item ->
                Card {
                    Row(Modifier.fillMaxWidth().padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(vertical = 12.dp)) {
                            Text(item.description, fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodyLarge)
                            if (item.hsnCode.isNotBlank())
                                Text("HSN: ${item.hsnCode}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { editing = item }) { Icon(Icons.Filled.Edit, contentDescription = "Edit") }
                        IconButton(onClick = { toDelete = item }) { Icon(Icons.Filled.Delete, contentDescription = "Delete") }
                    }
                }
            }
        }
    }

    editing?.let { item ->
        var desc by remember(item.id) { mutableStateOf(item.description) }
        var hsn by remember(item.id) { mutableStateOf(item.hsnCode) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (item.id == 0L) "Add item" else "Edit item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(desc, { desc = it }, label = { Text("Description *") },
                        singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(hsn, { hsn = it }, label = { Text("HSN code") },
                        singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(enabled = desc.isNotBlank(), onClick = {
                    val updated = item.copy(description = desc.trim(), hsnCode = hsn.trim())
                    if (item.id == 0L) state.addCatalog(updated) else state.updateCatalog(updated)
                    editing = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }

    toDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete item?") },
            text = { Text("Remove \"${item.description}\"? Existing invoices are not affected.") },
            confirmButton = { TextButton(onClick = { state.deleteCatalog(item); toDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageBillToScreen(state: AppState, onBack: () -> Unit) {
    var editing by remember { mutableStateOf<BillTo?>(null) }
    var toDelete by remember { mutableStateOf<BillTo?>(null) }
    val parties = state.billTo.sortedBy { it.name.lowercase() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Bill-To List") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = BillTo(name = "") }) {
                Icon(Icons.Filled.Add, contentDescription = "Add")
            }
        }
    ) { pad ->
        LazyColumn(contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(pad)) {
            items(parties, key = { it.id }) { party ->
                Card {
                    Row(Modifier.fillMaxWidth().padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(vertical = 12.dp)) {
                            Text(party.name, fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodyLarge)
                            if (party.address.isNotBlank())
                                Text(party.address, style = MaterialTheme.typography.bodySmall)
                            if (party.gstin.isNotBlank())
                                Text("GSTIN: ${party.gstin}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { editing = party }) { Icon(Icons.Filled.Edit, contentDescription = "Edit") }
                        IconButton(onClick = { toDelete = party }) { Icon(Icons.Filled.Delete, contentDescription = "Delete") }
                    }
                }
            }
        }
    }

    editing?.let { party ->
        var name by remember(party.id) { mutableStateOf(party.name) }
        var address by remember(party.id) { mutableStateOf(party.address) }
        var gstin by remember(party.id) { mutableStateOf(party.gstin) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (party.id == 0L) "Add Bill-To" else "Edit Bill-To") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Name *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(address, { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(gstin, { gstin = it.uppercase() }, label = { Text("GSTIN") },
                        singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = {
                    val updated = party.copy(name = name.trim(), address = address.trim(), gstin = gstin.trim())
                    if (party.id == 0L) state.addBillTo(updated) else state.updateBillTo(updated)
                    editing = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }

    toDelete?.let { party ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete?") },
            text = { Text("Remove \"${party.name}\" from the Bill-To list?") },
            confirmButton = { TextButton(onClick = { state.deleteBillTo(party); toDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}
