package com.ali.invertermonitor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    val vm: MainViewModel = viewModel()
                    val state by vm.state.collectAsStateWithLifecycle()
                    Box(Modifier.safeDrawingPadding()) {
                        if (state.loggedIn) Dashboard(state, vm) else LoginScreen(state, vm::login)
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(state: UiState, onLogin: (String, String) -> Unit) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Inverter Monitor", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text("Sign in with your i.Solar account", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(user, { user = it }, label = { Text("i.Solar username") },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(pass, { pass = it }, label = { Text("Password") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(20.dp))
        Button(onClick = { onLogin(user, pass) }, enabled = !state.busy && user.isNotBlank() && pass.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()) {
            Text(if (state.busy) "Signing in…" else "Sign in")
        }
        state.error?.let {
            Spacer(Modifier.height(16.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun Dashboard(state: UiState, vm: MainViewModel) {
    var showAll by remember { mutableStateOf(false) }
    val data = state.data
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Inverter", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        if (state.updatedAt.isNotEmpty()) "Updated ${state.updatedAt} · refreshes every 30 s" else "Loading…",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                TextButton(onClick = vm::refreshNow, enabled = !state.busy) { Text("Refresh") }
                TextButton(onClick = vm::logout) { Text("Sign out") }
            }
            if (state.devices.size > 1) {
                Row { state.devices.forEach { sn ->
                    FilterChip(selected = sn == state.deviceSn, onClick = { vm.selectDevice(sn) },
                        label = { Text(sn) }, modifier = Modifier.padding(end = 8.dp))
                } }
            } else if (state.deviceSn.isNotEmpty()) {
                Text("SN ${state.deviceSn}", style = MaterialTheme.typography.bodySmall)
            }
            state.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            if (state.busy && data == null) {
                Spacer(Modifier.height(24.dp))
                CircularProgressIndicator()
            }
        }
        if (data != null) {
            items(SECTIONS) { section ->
                val rows = section.fields.filter { data.has(it.key) && !data.isNull(it.key) }
                    .distinctBy { it.label }
                if (rows.isNotEmpty()) {
                    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Text(section.title, fontWeight = FontWeight.Bold)
                            rows.forEach { f -> ValueRow(f.label, data.optString(f.key), f.unit) }
                        }
                    }
                }
            }
            item {
                TextButton(onClick = { showAll = !showAll }) {
                    Text(if (showAll) "Hide all raw fields" else "Show all raw fields")
                }
            }
            if (showAll) {
                items(rawFields(data)) { (k, v) -> ValueRow(k, v, "") }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun ValueRow(label: String, value: String, unit: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, Modifier.weight(1f))
        Text(if (unit.isEmpty()) value else "$value $unit", fontWeight = FontWeight.Medium)
    }
}

fun rawFields(data: JSONObject): List<Pair<String, String>> =
    data.keys().asSequence().sorted().map { k ->
        val v = data.opt(k)
        k to (if (v is JSONObject || v is org.json.JSONArray) v.toString().take(120) else v.toString())
    }.toList()
