package com.jhautomobile.taxinvoice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateInvoiceScreen(
    state: AppState,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
) {
    val profile = state.profile
    val nextNo = remember { state.nextInvoiceNo() }

    var customerName by remember { mutableStateOf("") }
    var customerAddress by remember { mutableStateOf("") }
    var regNo by remember { mutableStateOf("") }
    var vehicleModel by remember { mutableStateOf("") }
    var chassisNo by remember { mutableStateOf("") }
    var engineNo by remember { mutableStateOf("") }
    var billToId by remember { mutableStateOf<Long?>(null) }
    var cgst by remember { mutableStateOf(trimNum(profile?.defaultCgstPercent ?: 9.0)) }
    var sgst by remember { mutableStateOf(trimNum(profile?.defaultSgstPercent ?: 9.0)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Invoice #$nextNo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(24.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier.widthIn(max = 620.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Enter the customer details. After saving, open the invoice to add items.",
                    style = MaterialTheme.typography.bodyMedium)
                SectionTitle("Customer details")
                OutlinedTextField(customerName, { customerName = it }, label = { Text("Customer name *") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(customerAddress, { customerAddress = it }, label = { Text("Address") },
                    modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(regNo, { regNo = it.uppercase() }, label = { Text("Reg no.") },
                        singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(vehicleModel, { vehicleModel = it }, label = { Text("Vehicle model") },
                        singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(chassisNo, { chassisNo = it }, label = { Text("Chassis no.") },
                        singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(engineNo, { engineNo = it }, label = { Text("Engine no.") },
                        singleLine = true, modifier = Modifier.weight(1f))
                }

                HorizontalDivider()
                SectionTitle("Bill To")
                DropdownField(
                    label = "Bill To",
                    options = listOf<Pair<Long?, String>>(null to "None") +
                        state.billTo.map { it.id as Long? to it.name },
                    selectedKey = billToId,
                    onSelect = { billToId = it },
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider()
                SectionTitle("Tax rates (applied to items you add)")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(cgst, { cgst = it }, label = { Text("CGST %") },
                        singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(sgst, { sgst = it }, label = { Text("SGST %") },
                        singleLine = true, modifier = Modifier.weight(1f))
                }

                Button(
                    onClick = {
                        val party = state.billTo.firstOrNull { it.id == billToId }
                        val id = state.createInvoice(
                            Invoice(
                                invoiceNo = nextNo,
                                dateMillis = System.currentTimeMillis(),
                                customerName = customerName.trim(),
                                customerAddress = customerAddress.trim(),
                                regNo = regNo.trim(),
                                vehicleModel = vehicleModel.trim(),
                                chassisNo = chassisNo.trim(),
                                engineNo = engineNo.trim(),
                                billToName = party?.name ?: "",
                                billToAddress = party?.address ?: "",
                                billToGstin = party?.gstin ?: "",
                                cgstPercent = cgst.toDoubleOrNull() ?: 0.0,
                                sgstPercent = sgst.toDoubleOrNull() ?: 0.0,
                            )
                        )
                        onSaved(id)
                    },
                    enabled = customerName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save & Add Items") }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}
