//package com.example.robotminisumo
//
//import android.annotation.SuppressLint
//import android.os.Bundle
//import androidx.fragment.app.FragmentActivity
//import androidx.activity.compose.setContent
//import androidx.compose.runtime.Composable
//import com.example.robotminisumo.ui.theme.RobotMiniSumoTheme
//import mx.com.robotminisumo.appUI.navigation.AppsNavigation
//
//class MainActivity : FragmentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContent {
//            MyApp(this)
//        }
//    }
//}
//
//@Composable
//fun MyApp(activity: FragmentActivity) {
//    RobotMiniSumoTheme {
//        AppsNavigation(activity)
//    }
//}
@file:SuppressLint("MissingPermission")
package com.example.robotminisumo

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.Composable
import androidx.activity.compose.setContent
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.robotminisumo.ui.theme.RobotMiniSumoTheme
import mx.com.robotminisumo.appUI.navigation.AppsNavigation

class MainActivity : FragmentActivity() {

    private val requiredPermissions = arrayOf(
        Manifest.permission.BLUETOOTH,
        Manifest.permission.BLUETOOTH_ADMIN,
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var enableBluetoothLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Registrar lanzadores primero
        permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val denied = permissions.entries.filter { !it.value }
            if (denied.isNotEmpty()) {
                Toast.makeText(
                    this,
                    "Se necesitan permisos para usar Bluetooth correctamente",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            } else {
                checkBluetoothEnabled()
            }
        }

        enableBluetoothLauncher = registerForActivityResult(
            StartActivityForResult()
        ) { result ->
            val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
            if (bluetoothAdapter != null && bluetoothAdapter.isEnabled) {
                setupContent()
            } else {
                Toast.makeText(this, "Bluetooth no activado, cerrando app", Toast.LENGTH_LONG).show()
                finish()
            }
        }

        checkAndRequestPermissions()
    }

    private fun checkAndRequestPermissions() {
        val missingPermissions = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missingPermissions.isNotEmpty()) {
            permissionLauncher.launch(missingPermissions.toTypedArray())
        } else {
            checkBluetoothEnabled()
        }
    }

    @SuppressLint("MissingPermission")
    private fun checkBluetoothEnabled() {
        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth no está soportado", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            enableBluetoothLauncher.launch(enableBtIntent)
        } else {
            setupContent()
        }
    }

    private fun setupContent() {
        setContent {
            MyApp(this)
        }
    }
}

@Composable
fun MyApp(activity: FragmentActivity) {
    RobotMiniSumoTheme {
        AppsNavigation(activity)
    }
}
