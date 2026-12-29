package com.example.labpdm.todo.ui.items

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.labpdm.R
import com.example.labpdm.core.ShakeEffect
import com.example.labpdm.core.userMessage
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemsScreen(onItemClick: (id: String?) -> Unit, onAddItem: () -> Unit, onLogout: () -> Unit) {
    Log.d("ItemsScreen", "recompose")
    val itemsViewModel = viewModel<ItemsViewModel>(factory = ItemsViewModel.Factory)
    val state = itemsViewModel.uiState

    // shaking the phone syncs with the server
    ShakeEffect(onShake = itemsViewModel::syncNow)

    // the sync icon turns once more every time a sync is asked for
    val syncRotation by animateFloatAsState(
        targetValue = state.manualSyncs * 360f,
        animationSpec = tween(durationMillis = 700),
        label = "syncRotation"
    )
    // the add button pops in when the screen opens
    var showFab by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { showFab = true }
    // kept so the message can still be read while it fades out
    var shownError by remember { mutableStateOf<Throwable?>(null) }
    if (state.error != null) shownError = state.error

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.items)) },
                actions = {
                    IconButton(onClick = itemsViewModel::syncNow) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Sync now",
                            modifier = Modifier.rotate(syncRotation)
                        )
                    }
                    TextButton(onClick = onLogout) { Text("Log out") }
                }
            )
        },
        floatingActionButton = {
            AnimatedVisibility(visible = showFab, enter = scaleIn() + fadeIn()) {
                FloatingActionButton(
                    onClick = {
                        Log.d("ItemsScreen", "add")
                        onAddItem()
                    },
                ) { Icon(Icons.Rounded.Add, "Add") }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            // the messages grow in and fade out instead of making the list jump
            AnimatedVisibility(visible = !state.isOnline) {
                Text(
                    text = "Offline - changes are saved on the phone and sent when you are online",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            AnimatedVisibility(visible = state.error != null) {
                Text(
                    text = "Could not reach the server - ${shownError?.userMessage()}",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            state.lastSync?.let {
                Text(
                    text = "Last sync: ${DateFormat.getDateTimeInstance().format(Date(it))}",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            ItemList(
                itemList = state.items,
                onItemClick = onItemClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview
@Composable
fun PreviewItemsScreen() {
    ItemsScreen(onItemClick = {}, onAddItem = {}, onLogout = {})
}
