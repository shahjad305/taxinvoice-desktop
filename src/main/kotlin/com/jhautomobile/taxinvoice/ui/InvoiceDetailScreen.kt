package com.jhautomobile.taxinvoice.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jhautomobile.taxinvoice.data.AppState
import com.jhautomobile.taxinvoice.data.CatalogItem
import com.jhautomobile.taxinvoice.data.Invoice
import com.jhautomobile.taxinvoice.data.InvoiceLine
import com.jhautomobile.taxinvoice.pdf.PdfExporter
import com.jhautomobile.taxinvoice.util.Dates
import com.jhautomobile.taxinvoice.util.Money
import java.awt.Desktop

private data class LineInput(val description: String, val hsnCode: String, val qty: Int, val total: Double)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceDetailScreen(
    state: AppState,
    invoiceId: Long,
    onBack: () -> Unit,
) {
    val inv = state.invoiceById(invoiceId)
    val profile = state.profile

    // If the invoice was deleted, leave.
    LaunchedEffect(inv == null) { if (inv == null) onBack() }
    if (inv == null || profile == null) return

    var confirmDelete by remember { mutableStateOf(false) }
    var showEditDetails by remember { mutableStateOf(false) }
    var editingLine by remember { mutableStateOf<InvoiceLine?>(null) }
    var showAddLine by remember { mutableStateOf(false) }
    var exportMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Invoice #${inv.invoiceNo}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete invoice")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(24.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // Customer details
                Card {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(inv.customerName, fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { showEditDetails = true }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit details")
                            }
                        }
                        Field("Date", Dates.format(inv.dateMillis))
                        if (inv.customerAddress.isNotBlank()) Field("Address", inv.customerAddress)
                        if (inv.regNo.isNotBlank()) Field("Reg No", inv.regNo)
                        if (inv.vehicleModel.isNotBlank()) Field("Vehicle", inv.vehicleModel)
                        if (inv.chassisNo.isNotBlank()) Field("Chassis", inv.chassisNo)
                        if (inv.engineNo.isNotBlank()) Field("Engine", inv.engineNo)
                        if (inv.billToName.isNotBlank()) Field("Bill To", inv.billToName)
                        Field("Tax", "CGST ${trimNum(inv.cgstPercent)}% + SGST ${trimNum(inv.sgstPercent)}%")
                    }
                }

                // Items
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("Items (${inv.lines.size})", fontWeight = FontWeight.Bold)
                        HorizontalDivider(Modifier.padding(vertical = 6.dp))
                        if (inv.lines.isEmpty()) {
                            Text("No items yet. Click \"Add item\" below.",
                                style = MaterialTheme.typography.bodyMedium)
                        }
                        inv.lines.sortedBy { it.serial }.forEach { line ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${line.serial}. ${line.description}",
                                        fontWeight = FontWeight.Medium,
                                        style = MaterialTheme.typography.bodyMedium)
                                    Text("HSN ${line.hsnCode.ifBlank { "-" }}  •  Qty ${line.qty}  •  " +
                                        "Unit ${Money.format(line.unitPrice)}  •  ₹ ${Money.format(line.totalAmount)}",
                                        style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { editingLine = line }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit item")
                                }
                                IconButton(onClick = { state.deleteLine(inv.id, line.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove item")
                                }
                            }
                            HorizontalDivider()
                        }
                        OutlinedButton(onClick = { showAddLine = true },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Text("  Add item")
                        }
                        HorizontalDivider(Modifier.padding(vertical = 6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total (taxable)"); Text(Money.format(inv.taxableTotal))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("CGST @ ${trimNum(inv.cgstPercent)}%"); Text(Money.format(inv.cgstTotal))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("SGST @ ${trimNum(inv.sgstPercent)}%"); Text(Money.format(inv.sgstTotal))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total GST", fontWeight = FontWeight.Bold)
                            Text(Money.format(inv.totalGst), fontWeight = FontWeight.Bold)
                        }
                        if (inv.roundOff != 0.0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Round Off"); Text(Money.format(inv.roundOff))
                            }
                        }
                        HorizontalDivider(Modifier.padding(vertical = 6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Grand Total", fontWeight = FontWeight.Bold)
                            Text("₹ ${Money.format(inv.grandTotal)}", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Button(
                    onClick = {
                        exportMsg = try {
                            val file = PdfExporter.generate(profile, inv)
                            if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(file)
                            "Saved & opened: ${file.absolutePath}"
                        } catch (e: Exception) {
                            "Saved to the TaxInvoice folder. (Couldn't auto-open: ${e.message})"
                        }
                    },
                    enabled = inv.lines.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Text("  Export / Open PDF")
                }
                exportMsg?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    if (showAddLine) {
        ItemDialog("Add item", LineInput("", "", 1, 0.0), state.catalog.toList(),
            inv.cgstPercent, inv.sgstPercent,
            onDismiss = { showAddLine = false },
            onSave = { input ->
                state.addLine(inv.id, lineFrom(input, inv.cgstPercent, inv.sgstPercent))
                showAddLine = false
            })
    }
    editingLine?.let { line ->
        ItemDialog("Edit item",
            LineInput(line.description, line.hsnCode, line.qty, line.totalAmount),
            state.catalog.toList(), inv.cgstPercent, inv.sgstPercent,
            onDismiss = { editingLine = null },
            onSave = { input ->
                state.updateLine(inv.id, lineFrom(input, inv.cgstPercent, inv.sgstPercent).copy(
                    id = line.id, serial = line.serial))
                editingLine = null
            })
    }
    if (showEditDetails) {
        EditDetailsDialog(state, inv, onDismiss = { showEditDetails = false })
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete invoice?") },
            text = { Text("This permanently removes invoice #${inv.invoiceNo}.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; state.deleteInvoice(inv.id); onBack() }) {
                    Text("Delete")
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}

private fun lineFrom(input: LineInput, cgst: Double, sgst: Double): InvoiceLine {
    val unit = Money.unitPriceFromTotal(input.total / input.qty.coerceAtLeast(1), cgst, sgst)
    return InvoiceLine(
        description = input.description, hsnCode = input.hsnCode, qty = input.qty,
        unitPrice = unit, cgstPercent = cgst, sgstPercent = sgst, totalAmount = Money.round2(input.total)
    )
}

@Composable
private fun Field(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text("$label: ", fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ItemDialog(
    title: String,
    initial: LineInput,
    catalog: List<CatalogItem>,
    cgst: Double,
    sgst: Double,
    onDismiss: () -> Unit,
    onSave: (LineInput) -> Unit,
) {
    var description by remember { mutableStateOf(initial.description) }
    var hsn by remember { mutableStateOf(initial.hsnCode) }
    var qtyText by remember { mutableStateOf(initial.qty.toString()) }
    var totalText by remember { mutableStateOf(if (initial.total == 0.0) "" else Money.format(initial.total)) }
    var showSuggestions by remember { mutableStateOf(false) }

    val qty = qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 1
    val total = totalText.toDoubleOrNull() ?: 0.0
    val unit = Money.unitPriceFromTotal(total / qty, cgst, sgst)
    val query = description.trim()
    val matches = if (query.isBlank()) catalog
    else catalog.filter { it.description.contains(query, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; showSuggestions = true },
                    label = { Text("Search / type item *") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (showSuggestions && matches.isNotEmpty()) {
                    Surface(tonalElevation = 2.dp) {
                        Column(Modifier.fillMaxWidth().heightIn(max = 170.dp).verticalScroll(rememberScrollState())) {
                            matches.take(50).forEach { item ->
                                Text(
                                    "${item.description}   (HSN ${item.hsnCode})",
                                    modifier = Modifier.fillMaxWidth()
                                        .clickable {
                                            description = item.description
                                            hsn = item.hsnCode
                                            showSuggestions = false
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                HorizontalDivider()
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(hsn, { hsn = it }, label = { Text("HSN") },
                        singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(qtyText, { qtyText = it.filter(Char::isDigit) },
                        label = { Text("Qty") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(totalText, { totalText = it },
                    label = { Text("Total Amount (incl. tax) *") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Unit price (before tax): ${Money.format(unit)}  •  " +
                    "CGST ${trimNum(cgst)}% + SGST ${trimNum(sgst)}%",
                    style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(
                enabled = description.isNotBlank() && total > 0.0,
                onClick = { onSave(LineInput(description.trim(), hsn.trim(), qty, total)) }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EditDetailsDialog(state: AppState, inv: Invoice, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(inv.customerName) }
    var address by remember { mutableStateOf(inv.customerAddress) }
    var regNo by remember { mutableStateOf(inv.regNo) }
    var model by remember { mutableStateOf(inv.vehicleModel) }
    var chassis by remember { mutableStateOf(inv.chassisNo) }
    var engine by remember { mutableStateOf(inv.engineNo) }
    var cgst by remember { mutableStateOf(trimNum(inv.cgstPercent)) }
    var sgst by remember { mutableStateOf(trimNum(inv.sgstPercent)) }
    var billToId by remember {
        mutableStateOf(state.billTo.firstOrNull { it.name == inv.billToName }?.id)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(name, { name = it }, label = { Text("Customer name *") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(address, { address = it }, label = { Text("Address") },
                    modifier = Modifier.fillMaxWidth())
                OutlinedTextField(regNo, { regNo = it.uppercase() }, label = { Text("Reg no.") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(model, { model = it }, label = { Text("Vehicle model") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(chassis, { chassis = it }, label = { Text("Chassis no.") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(engine, { engine = it }, label = { Text("Engine no.") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                DropdownField(
                    label = "Bill To",
                    options = listOf<Pair<Long?, String>>(null to "None") +
                        state.billTo.map { it.id as Long? to it.name },
                    selectedKey = billToId,
                    onSelect = { billToId = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(cgst, { cgst = it }, label = { Text("CGST %") },
                        singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(sgst, { sgst = it }, label = { Text("SGST %") },
                        singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    val party = state.billTo.firstOrNull { it.id == billToId }
                    val newCgst = cgst.toDoubleOrNull() ?: 0.0
                    val newSgst = sgst.toDoubleOrNull() ?: 0.0
                    state.updateInvoice(
                        inv.copy(
                            customerName = name.trim(), customerAddress = address.trim(),
                            regNo = regNo.trim(), vehicleModel = model.trim(),
                            chassisNo = chassis.trim(), engineNo = engine.trim(),
                            billToName = party?.name ?: "", billToAddress = party?.address ?: "",
                            billToGstin = party?.gstin ?: "",
                        )
                    )
                    // Recompute line unit prices if tax changed.
                    state.applyTaxToLines(inv.id, newCgst, newSgst)
                    onDismiss()
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
