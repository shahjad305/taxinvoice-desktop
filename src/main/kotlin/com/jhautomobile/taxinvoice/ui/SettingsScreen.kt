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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import com.jhautomobile.taxinvoice.data.AppState
import com.jhautomobile.taxinvoice.data.WorkshopProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: AppState,
    isFirstRun: Boolean,
    onDone: () -> Unit,
    onBack: () -> Unit,
) {
    val p = state.profile
    var name by remember { mutableStateOf(p?.name ?: "") }
    var gstin by remember { mutableStateOf(p?.gstin ?: "") }
    var mobile by remember { mutableStateOf(p?.mobile ?: "") }
    var address by remember { mutableStateOf(p?.address ?: "") }
    var cgst by remember { mutableStateOf(trimNum(p?.defaultCgstPercent ?: 9.0)) }
    var sgst by remember { mutableStateOf(trimNum(p?.defaultSgstPercent ?: 9.0)) }
    var firstNo by remember { mutableStateOf((p?.firstInvoiceNo ?: 1).toString()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isFirstRun) "Set up your workshop" else "Settings") },
                navigationIcon = {
                    if (!isFirstRun) IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(24.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isFirstRun) {
                    Text("Enter your workshop details. These appear on every invoice. You can change them later in Settings.")
                }
                OutlinedTextField(name, { name = it }, label = { Text("Workshop name *") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(gstin, { gstin = it.uppercase() }, label = { Text("GSTIN *") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(mobile, { mobile = it }, label = { Text("Mobile no.") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(address, { address = it }, label = { Text("Address") },
                    minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(cgst, { cgst = it }, label = { Text("Default CGST %") },
                        singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(sgst, { sgst = it }, label = { Text("Default SGST %") },
                        singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(firstNo, { firstNo = it.filter(Char::isDigit) },
                    label = { Text("Starting invoice no.") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        state.saveProfile(
                            WorkshopProfile(
                                name = name.trim(),
                                gstin = gstin.trim(),
                                mobile = mobile.trim(),
                                address = address.trim(),
                                defaultCgstPercent = cgst.toDoubleOrNull() ?: 0.0,
                                defaultSgstPercent = sgst.toDoubleOrNull() ?: 0.0,
                                firstInvoiceNo = firstNo.toIntOrNull() ?: 1,
                            )
                        )
                        onDone()
                    },
                    enabled = name.isNotBlank() && gstin.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (isFirstRun) "Save & Continue" else "Save") }
            }
        }
    }
}

fun trimNum(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
