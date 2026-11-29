package com.example.labpdm

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.example.labpdm.ui.theme.LabPDMTheme

class MainActivity : ComponentActivity() {
    private val localNetworkPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // from Android 17 the user has to allow connections to the local network
        if (Build.VERSION.SDK_INT >= 37) {
            localNetworkPermission.launch("android.permission.ACCESS_LOCAL_NETWORK")
        }
        val container = (application as MyApplication).container
        setContent {
            LabPDMTheme {
                AppNavHost(container)
            }
        }
    }
}
