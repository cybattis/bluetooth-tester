package com.example.bluetooth_tester

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.juul.kable.Advertisement
import com.juul.kable.Scanner
import com.juul.kable.characteristicOf
import com.juul.kable.peripheral
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch

@Composable
@Preview
fun App() {
    MaterialTheme {
        var isScanning by remember { mutableStateOf(false) }
        val discoveredDevices = remember { mutableStateListOf<Advertisement>() }
        val fetchedNames = remember { mutableStateMapOf<String, String>() }
        val failedDevices = remember { mutableSetOf<String>() }
        val resolvingDevices = remember { mutableSetOf<String>() }
        val coroutineScope = rememberCoroutineScope()

        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Button(onClick = {
                if (isScanning) {
                    isScanning = false
                    coroutineScope.coroutineContext.cancelChildren()
                } else {
                    isScanning = true
                    discoveredDevices.clear()
                    fetchedNames.clear()
                    failedDevices.clear()
                    resolvingDevices.clear()
                    coroutineScope.launch {
                        try {
                            val scanner = Scanner()
                            scanner.advertisements.collect { adv ->
                                // Filter out extremely weak signals
                                if (adv.rssi < -90) return@collect
                                if (failedDevices.contains(adv.identifier.toString())) return@collect

                                // Update or add device
                                val index = discoveredDevices.indexOfFirst { it.identifier == adv.identifier }
                                if (index != -1) {
                                    discoveredDevices[index] = adv // Update with newer RSSI/name data
                                } else {
                                    val hasKnownName = !adv.name.isNullOrBlank() || !adv.peripheralName.isNullOrBlank()
                                    if (hasKnownName) {
                                        discoveredDevices.add(adv)
                                    } else {
                                        val identifier = adv.identifier.toString()
                                        if (!resolvingDevices.contains(identifier)) {
                                            resolvingDevices.add(identifier)
                                            discoveredDevices.add(adv) // Temporarily add while resolving

                                            coroutineScope.launch {
                                                try {
                                                    val peripheral = peripheral(adv)
                                                    peripheral.connect()
                                                    val nameChar = characteristicOf(
                                                        service = "00001800-0000-1000-8000-00805f9b34fb",
                                                        characteristic = "00002a00-0000-1000-8000-00805f9b34fb"
                                                    )
                                                    val bytes = peripheral.read(nameChar)
                                                    val nameStr = bytes.decodeToString()
                                                    peripheral.disconnect()

                                                    if (nameStr.isNotBlank()) {
                                                        fetchedNames[identifier] = nameStr
                                                    } else {
                                                        failedDevices.add(identifier)
                                                        discoveredDevices.removeAll { it.identifier == adv.identifier }
                                                    }
                                                } catch (e: Exception) {
                                                    println("Auto-resolution failed for ${adv.identifier}: ${e.message}")
                                                    failedDevices.add(identifier)
                                                    discoveredDevices.removeAll { it.identifier == adv.identifier }
                                                } finally {
                                                    resolvingDevices.remove(identifier)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Sort the snapshot of devices: named devices first, then by RSSI descending
                                val sorted = discoveredDevices.sortedWith(
                                    compareByDescending { adv: Advertisement ->
                                        !((adv.name ?: adv.peripheralName ?: fetchedNames[adv.identifier.toString()]).isNullOrBlank())
                                    }.thenByDescending { it.rssi }
                                )
                                discoveredDevices.clear()
                                discoveredDevices.addAll(sorted)
                            }
                        } catch (e: Exception) {
                            println("Scan failed: ${e.message}")
                            isScanning = false
                        }
                    }
                }
            }) {
                Text(if (isScanning) "Stop Scan" else "Start Scan")
            }

            if (isScanning) {
                CircularProgressIndicator()
            }

            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                items(discoveredDevices, key = { it.identifier }) { device ->
                    val isResolving = resolvingDevices.contains(device.identifier.toString())
                    val resolvedName = fetchedNames[device.identifier.toString()] ?: device.name ?: device.peripheralName ?: if (isResolving) "Resolving..." else "Unknown"
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)) {
                        Text(text = "Name: $resolvedName", style = MaterialTheme.typography.titleMedium)
                        Text(text = "ID: ${device.identifier}", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "RSSI: ${device.rssi}", style = MaterialTheme.typography.bodySmall)

                        val uuids = device.uuids.joinToString(", ") { it.toString() }
                        if (uuids.isNotEmpty()) {
                            Text(text = "UUIDs: $uuids", style = MaterialTheme.typography.bodySmall)
                        }

                        if (device.manufacturerData != null) {
                            Text(text = "Has Manufacturer Data", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}