package com.example.labpdm

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.example.labpdm.ui.theme.LabPDMTheme

class MainActivity : ComponentActivity() {
    private val permissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        askForPermissions()
        val container = (application as MyApplication).container
        setContent {
            LabPDMTheme {
                AppNavHost(container)
            }
        }
    }

    private fun askForPermissions() {
        val needed = mutableListOf<String>()
        // from Android 13 the user has to allow notifications
        if (Build.VERSION.SDK_INT >= 33) needed += "android.permission.POST_NOTIFICATIONS"
        // from Android 17 the user has to allow connections to the local network
        if (Build.VERSION.SDK_INT >= 37) needed += "android.permission.ACCESS_LOCAL_NETWORK"
        if (needed.isNotEmpty()) permissions.launch(needed.toTypedArray())
    }
}
