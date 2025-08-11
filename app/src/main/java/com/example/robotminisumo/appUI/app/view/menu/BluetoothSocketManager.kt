@file:Suppress("MissingPermission")

package com.example.robotminisumo.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.util.Log
import java.io.IOException
import java.util.*
import kotlin.concurrent.thread

@SuppressLint("MissingPermission")
object BluetoothSocketManager {

    private val TAG = "BluetoothSocketManager"

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var bluetoothSocket: BluetoothSocket? = null

    private val sppUUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    fun connectToDevice(device: BluetoothDevice, onConnected: (Boolean) -> Unit) {
        thread {
            try {
                bluetoothAdapter?.cancelDiscovery()

                val socket = device.createRfcommSocketToServiceRecord(sppUUID)
                socket.connect()
                bluetoothSocket = socket

                Log.d(TAG, "Conectado a dispositivo: ${device.name ?: device.address}")
                onConnected(true)
            } catch (e: SecurityException) {
                Log.e(TAG, "Permiso denegado: ${e.message}")
                onConnected(false)
            } catch (e: IOException) {
                Log.e(TAG, "Error al conectar: ${e.message}")
                closeConnection()
                onConnected(false)
            }
        }
    }

    fun sendCommand(command: String) {
        try {
            bluetoothSocket?.outputStream?.write(command.toByteArray())
            bluetoothSocket?.outputStream?.flush()
            Log.d(TAG, "Comando enviado: $command")
        } catch (e: IOException) {
            Log.e(TAG, "Error al enviar comando: ${e.message}")
        }
    }

    fun isConnected(): Boolean = bluetoothSocket != null

    fun closeConnection() {
        try {
            bluetoothSocket?.close()
            bluetoothSocket = null
        } catch (e: IOException) {
            Log.e(TAG, "Error al cerrar conexión: ${e.message}")
        }
    }

    fun getConnectedDeviceName(): String? {
        return bluetoothSocket?.remoteDevice?.name
    }
}