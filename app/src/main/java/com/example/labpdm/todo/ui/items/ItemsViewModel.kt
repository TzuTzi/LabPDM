package com.example.labpdm.todo.ui.items

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.labpdm.MyApplication
import com.example.labpdm.core.NetworkMonitor
import com.example.labpdm.core.TAG
import com.example.labpdm.todo.data.ItemRepository
import com.example.labpdm.todo.data.local.TodoEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class ItemsUiState(
    val items: List<TodoEntity> = emptyList(),
    val isOnline: Boolean = true,
    val lastSync: Long? = null,
    val error: Throwable? = null,
    // how many times the user asked for a sync (button or shake); the sync icon spins on each
    val manualSyncs: Int = 0,
)

class ItemsViewModel(
    private val itemRepository: ItemRepository,
    networkMonitor: NetworkMonitor,
) : ViewModel() {
    var uiState by mutableStateOf(ItemsUiState())
        private set

    init {
        Log.d(TAG, "init")
        // the screen shows what is in the database, so it also works offline
        viewModelScope.launch {
            itemRepository.items.collect { uiState = uiState.copy(items = it) }
        }
        viewModelScope.launch {
            itemRepository.lastSync.collect { uiState = uiState.copy(lastSync = it) }
        }
        // while the phone is online, the server list is read again every AUTO_SYNC_SECONDS seconds
        viewModelScope.launch {
            networkMonitor.isOnline.collectLatest { online ->
                uiState = uiState.copy(isOnline = online)
                while (online) {
                    refresh()
                    delay(AUTO_SYNC_SECONDS * 1000)
                }
            }
        }
    }

    // sync button or a shake of the phone
    fun syncNow() {
        uiState = uiState.copy(manualSyncs = uiState.manualSyncs + 1)
        viewModelScope.launch { refresh() }
    }

    private suspend fun refresh() {
        Log.d(TAG, "refresh...")
        try {
            itemRepository.pushPending()
            itemRepository.refresh()
            uiState = uiState.copy(error = null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            uiState = uiState.copy(error = e)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyApplication
                ItemsViewModel(app.container.itemRepository, app.container.networkMonitor)
            }
        }
    }
}

// slow on purpose, so the automatic sync can be watched; lower it for a faster refresh
private const val AUTO_SYNC_SECONDS = 30L
