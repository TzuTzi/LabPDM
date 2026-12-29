package com.example.labpdm.todo.ui.item

import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.remember
import com.example.labpdm.core.rememberLocationRequest
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.ui.unit.dp
import com.example.labpdm.todo.ui.formatDueDate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.labpdm.R
import com.example.labpdm.core.Result
import com.example.labpdm.core.userMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemScreen(itemId: String?, onClose: () -> Unit) {
    val itemViewModel = viewModel<ItemViewModel>(
        key = itemId ?: "new",
        factory = ItemViewModel.Factory(itemId)
    )
    val itemUiState = itemViewModel.uiState
    var text by rememberSaveable(itemUiState.item.id) {mutableStateOf(itemUiState.item.task) }
    var done by rememberSaveable(itemUiState.item.id) { mutableStateOf(itemUiState.item.done) }
    var dueDate by rememberSaveable(itemUiState.item.id) { mutableStateOf(itemUiState.item.dueDate) }
    var latitude by rememberSaveable(itemUiState.item.id) { mutableStateOf(itemUiState.item.latitude) }
    var longitude by rememberSaveable(itemUiState.item.id) { mutableStateOf(itemUiState.item.longitude) }
    var showDueDatePicker by rememberSaveable { mutableStateOf(false) }
    var showMapPicker by rememberSaveable { mutableStateOf(false) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    val requestLocation = rememberLocationRequest { location ->
        if (location == null) {
            locationMessage = "Could not get your location. Allow the permission and turn location on."
        } else {
            latitude = location.latitude
            longitude = location.longitude
            locationMessage = null
        }
    }
    Log.d("ItemScreen", "recompose, text = $text")

    LaunchedEffect(itemUiState.submitResult) {
        Log.d("ItemScreen", "Submit = ${itemUiState.submitResult}")
        if (itemUiState.submitResult is Result.Success) {
            Log.d("ItemScreen", "Closing screen")
            onClose()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.item)) },
                actions = {
                    val isLoaded = itemId == null || itemUiState.item.id != null
                    val canSave = isLoaded && text.isNotBlank() &&
                            itemUiState.submitResult !is Result.Loading
                    Button(enabled = canSave, onClick = {
                        Log.d("ItemScreen", "save item text = $text")
                        itemViewModel.saveOrUpdateItem(text, done, dueDate, latitude, longitude)
                    }) { Text("Save") }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            if (itemUiState.submitResult is Result.Loading) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) { LinearProgressIndicator() }
            }
            Row {
                TextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Task") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Done", modifier = Modifier.weight(1f))
                    Switch(checked = done, onCheckedChange = { done = it })
                }
                Text("Due date: ${formatDueDate(dueDate)}")
                Row {
                    TextButton(onClick = { showDueDatePicker = true }) { Text("Change") }
                    TextButton(onClick = { dueDate = null }, enabled = dueDate != null) {
                        Text("Clear")
                    }
                }
                Text("Location", modifier = Modifier.padding(top = 8.dp))
                AnimatedContent(
                    targetState = latitude != null && longitude != null,
                    label = "locationText"
                ) { hasLocation ->
                    Text(
                        if (hasLocation) {
                            "%.5f, %.5f".format(latitude ?: 0.0, longitude ?: 0.0)
                        } else "No location set"
                    )
                }
                // the preview slides open when a location is set; tapping it opens the big map
                AnimatedVisibility(visible = latitude != null && longitude != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .padding(vertical = 8.dp)
                    ) {
                        LocationMap(latitude, longitude, Modifier.fillMaxSize())
                        // on top of the map, so the preview does not steal the scrolling
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showMapPicker = true }
                        )
                    }
                }
                Row {
                    TextButton(onClick = requestLocation) { Text("My location") }
                    TextButton(onClick = { showMapPicker = true }) { Text("Pick on map") }
                    TextButton(
                        onClick = { latitude = null; longitude = null },
                        enabled = latitude != null
                    ) { Text("Clear") }
                }
                locationMessage?.let { Text(it) }
                // set by the server, so they can only be read
                if (itemId != null) {
                    Text("ID: ${itemUiState.item.id ?: "-"}")
                    Text("Version: ${itemUiState.item.version}")
                    Text("Client ID: ${itemUiState.item.clientId ?: "-"}")
                }
            }
            if (showDueDatePicker) {
                DueDatePicker(
                    dueDate = dueDate,
                    onPick = { dueDate = it },
                    onDismiss = { showDueDatePicker = false }
                )
            }
            if (showMapPicker) {
                MapPickerDialog(
                    latitude = latitude,
                    longitude = longitude,
                    onSelect = { lat, lng -> latitude = lat; longitude = lng; showMapPicker = false },
                    onDismiss = { showMapPicker = false }
                )
            }
            val submitResult = itemUiState.submitResult
            if (submitResult is Result.Error) {
                Text(
                    text = "Request failed - ${submitResult.exception?.userMessage()}",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}


@Preview
@Composable
fun PreviewItemScreen() {
    ItemScreen(itemId = "0", onClose = {})
}
