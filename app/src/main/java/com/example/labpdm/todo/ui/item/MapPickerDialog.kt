package com.example.labpdm.todo.ui.item

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.labpdm.core.rememberLocationRequest

// A full screen map. Tap it to move the marker, then press Select to keep that place.
@Composable
fun MapPickerDialog(
    latitude: Double?,
    longitude: Double?,
    onSelect: (Double, Double) -> Unit,
    onDismiss: () -> Unit,
) {
    var pickedLat by remember { mutableStateOf(latitude) }
    var pickedLng by remember { mutableStateOf(longitude) }
    var message by remember { mutableStateOf<String?>(null) }
    val requestLocation = rememberLocationRequest { location ->
        if (location == null) {
            message = "Could not get your location. Allow the permission and turn location on."
        } else {
            pickedLat = location.latitude
            pickedLng = location.longitude
            message = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column {
                LocationMap(
                    latitude = pickedLat,
                    longitude = pickedLng,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    onPick = { lat, lng -> pickedLat = lat; pickedLng = lng }
                )
                Text(
                    text = message ?: "Tap the map to choose a place",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    TextButton(onClick = requestLocation) { Text("My location") }
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        enabled = pickedLat != null && pickedLng != null,
                        onClick = {
                            val lat = pickedLat
                            val lng = pickedLng
                            if (lat != null && lng != null) onSelect(lat, lng)
                        }
                    ) { Text("Select") }
                }
            }
        }
    }
}
