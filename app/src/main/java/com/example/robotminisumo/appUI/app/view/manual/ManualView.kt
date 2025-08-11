package com.example.robotminisumo.appUI.app.view.manual

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.pm.PackageManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.navigation.NavController
import com.example.robotminisumo.bluetooth.BluetoothSocketManager
import kotlin.math.atan2
import kotlin.math.hypot

@Composable
fun ManualView(navController: NavController?) {
    val context = LocalContext.current
    var isConnected by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var connecting by remember { mutableStateOf(false) }
    var deviceName by remember { mutableStateOf<String?>(null) }
    var sendStatus by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        connecting = true

        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        if (bluetoothAdapter == null) {
            errorMessage = "Bluetooth no soportado"
            connecting = false
            return@LaunchedEffect
        }

        if (!bluetoothAdapter.isEnabled) {
            errorMessage = "Bluetooth desactivado"
            connecting = false
            return@LaunchedEffect
        }

        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            errorMessage = "Permiso de ubicación requerido"
            connecting = false
            return@LaunchedEffect
        }

        isConnected = BluetoothSocketManager.isConnected()
        deviceName = BluetoothSocketManager.getConnectedDeviceName()
        connecting = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(text = "Modo Manual", style = MaterialTheme.typography.headlineMedium)

        if (connecting) {
            Text(text = "Conectando...", color = MaterialTheme.colorScheme.primary)
        } else if (!isConnected) {
            Text(text = errorMessage ?: "No conectado", color = MaterialTheme.colorScheme.error)
        } else {
            Text(
                text = "Conectado a: ${deviceName ?: "Desconocido"}",
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botones de movimiento
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ControlButton("Arriba", "U", isConnected) { sendStatus = it }

            Row(horizontalArrangement = Arrangement.Center) {
                ControlButton("Izquierda", "L", isConnected) { sendStatus = it }
                Spacer(modifier = Modifier.width(32.dp))
                ControlButton("Derecha", "R", isConnected) { sendStatus = it }
            }

            ControlButton("Abajo", "D", isConnected) { sendStatus = it }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text("Control Rampa", style = MaterialTheme.typography.bodyLarge)

        Row(horizontalArrangement = Arrangement.Center) {
            ControlButton("Bajar", "F", isConnected) { sendStatus = it }
            Spacer(modifier = Modifier.width(16.dp))
            ControlButton("Subir", "G", isConnected) { sendStatus = it }
        }


        // Joystick para servomotor
        Spacer(modifier = Modifier.height(40.dp))
        Text("Joystick Servomotor", style = MaterialTheme.typography.bodyLarge)
        JoystickView(isConnected) { command ->
            BluetoothSocketManager.sendCommand(command)
            sendStatus = "Comando '$command' enviado al servo"
        }

        sendStatus?.let {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = it, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
fun ControlButton(
    label: String,
    command: String,
    isConnected: Boolean,
    onStatusUpdate: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .padding(8.dp)
            .size(100.dp, 60.dp)
            .background(color = Color.DarkGray, shape = RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        if (isConnected) {
                            BluetoothSocketManager.sendCommand(command)
                            onStatusUpdate("Comando '$label' enviado")
                        }
                        tryAwaitRelease()
                        if (isConnected) {
                            BluetoothSocketManager.sendCommand("S")
                            onStatusUpdate("Comando 'Detener' enviado")
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = Color.White)
    }
}

@Composable
fun JoystickView(
    isConnected: Boolean,
    onDirectionChanged: (String) -> Unit
) {
    var knobPosition by remember { mutableStateOf(Offset.Zero) }
    val radius = 150f

    Box(
        modifier = Modifier
            .size(300.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        val newOffset = knobPosition + dragAmount
                        val distance = hypot(newOffset.x, newOffset.y)
                        if (distance <= radius) {
                            knobPosition = newOffset
                        }
                    },
                    onDragEnd = {
                        knobPosition = Offset.Zero
                        if (isConnected) onDirectionChanged("B") // volver al centro (servo 90°)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Círculo base
            drawCircle(
                color = Color.LightGray,
                radius = radius,
                center = center
            )

            // Knob del joystick
            drawCircle(
                color = Color.Blue,
                radius = 40f,
                center = center + knobPosition
            )
        }
    }

    LaunchedEffect(knobPosition) {
        if (!isConnected) return@LaunchedEffect

        val angle = atan2(knobPosition.y, knobPosition.x) * (180 / Math.PI)

        val command = when {
            angle < -30 && angle > -150 -> "A" // izquierda → 45°
            angle > 30 && angle < 150 -> "C"  // derecha → 135°
            else -> "B" // centro → 90°
        }

        onDirectionChanged(command)
    }
}

@Preview
@Composable
fun ManualViewPreview() {
    ManualView(navController = null)
}