@file:SuppressLint("MissingPermission")

package com.example.robotminisumo.appUI.app.view.menu

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.robotminisumo.bluetooth.BluetoothSocketManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BluetoothDevicesView(navController: NavController) {
    val context = LocalContext.current
    val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
    var pairedDevices by remember { mutableStateOf(setOf<BluetoothDevice>()) }
    var statusMessage by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (bluetoothAdapter == null) {
            statusMessage = "Bluetooth no soportado"
            return@LaunchedEffect
        }
        if (!bluetoothAdapter.isEnabled) {
            statusMessage = "Bluetooth desactivado"
            return@LaunchedEffect
        }

        pairedDevices = bluetoothAdapter.bondedDevices
        if (pairedDevices.isEmpty()) {
            statusMessage = "No hay dispositivos emparejados."
        }
    }

    Scaffold(
        topBar = { SmallTopAppBar(title = { Text("Dispositivos Bluetooth") }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Dispositivos emparejados:", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            if (pairedDevices.isEmpty()) {
                Text(statusMessage.ifEmpty { "No hay dispositivos emparejados." })
            } else {
                pairedDevices.forEach { device ->
                    Text(
                        text = device.name ?: device.address,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                statusMessage = "Conectando a ${device.name ?: device.address}..."
                                BluetoothSocketManager.connectToDevice(device) { connected ->
                                    coroutineScope.launch {
                                        if (connected) {
                                            statusMessage = "Conectado a ${device.name ?: device.address}"
                                            navController?.navigate("MenuView") // o como tengas la ruta
                                        } else {
                                            statusMessage = "No se pudo conectar"
                                        }
                                    }
                                }
                            }
                            .padding(vertical = 12.dp)
                    )
                    Divider()
                }
            }
            Spacer(Modifier.height(16.dp))
            if (statusMessage.isNotEmpty()) {
                Text(text = statusMessage, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}