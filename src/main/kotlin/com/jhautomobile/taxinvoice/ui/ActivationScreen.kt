package com.jhautomobile.taxinvoice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jhautomobile.taxinvoice.core.Activation
import com.jhautomobile.taxinvoice.core.ActivationStore
import kotlinx.coroutines.delay

@Composable
fun ActivationScreen(onActivated: () -> Unit) {
    val store = remember { ActivationStore() }
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var lockoutUntil by remember { mutableLongStateOf(store.lockoutUntil()) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val locked = lockoutUntil > now
    val remainingMs = (lockoutUntil - now).coerceAtLeast(0)

    LaunchedEffect(locked) {
        while (lockoutUntil > System.currentTimeMillis()) {
            now = System.currentTimeMillis()
            delay(1000)
        }
        now = System.currentTimeMillis()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.padding(bottom = 12.dp))
        Text("Activate Tax Invoice", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Enter your activation code to start using the app.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
        )
        OutlinedTextField(
            value = code,
            onValueChange = { code = it; error = null },
            label = { Text("Activation code") },
            singleLine = true,
            enabled = !locked,
            isError = error != null,
            modifier = Modifier.width(320.dp)
        )
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
        }
        if (locked) {
            val mins = remainingMs / 60000
            val secs = (remainingMs % 60000) / 1000
            Text(
                "Too many wrong attempts. Please wait %d:%02d.".format(mins, secs),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        Button(
            onClick = {
                if (Activation.verify(code)) {
                    store.setActivated()
                    onActivated()
                } else {
                    store.recordFailure()
                    lockoutUntil = store.lockoutUntil()
                    now = System.currentTimeMillis()
                    error = if (lockoutUntil > now) "Locked for 5 minutes."
                    else "Incorrect code. ${Activation.MAX_ATTEMPTS - store.attempts()} attempt(s) left."
                    code = ""
                }
            },
            enabled = !locked && code.isNotBlank(),
            modifier = Modifier.padding(top = 20.dp).width(320.dp)
        ) { Text("Activate") }
    }
}
