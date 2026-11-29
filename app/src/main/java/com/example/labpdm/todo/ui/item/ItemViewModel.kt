package com.example.labpdm.todo.ui.item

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
import com.example.labpdm.core.Result
import com.example.labpdm.core.TAG
import com.example.labpdm.todo.data.ItemRepository
import com.example.labpdm.todo.data.Todo
import kotlinx.coroutines.launch

data class ItemUiState(
    val itemId: String? = null,
    val item: Todo,
    val submitResult: Result<Todo>? = null,
)

class ItemViewModel(private val itemId: String?, private val itemRepository: ItemRepository) :
    ViewModel() {
    init {
        Log.d(TAG, "init")
    }

    var uiState: ItemUiState by mutableStateOf(
        ItemUiState(
            itemId = itemId,
            item = itemRepository.getItem(itemId)?.copy() ?: Todo(
                id = null,
                task = "",
                dueDate = null,
                version = 0,
                done = false
            )
        )
    )
        private set

    init {
        // not in the cache, for example after Android restarted the app
        if (itemId != null && uiState.item.id == null) loadItem(itemId)
    }

    private fun loadItem(id: String) {
        viewModelScope.launch {
            uiState = uiState.copy(submitResult = Result.Loading)
            uiState = try {
                uiState.copy(item = itemRepository.load(id), submitResult = null)
            } catch (e: Exception) {
                uiState.copy(submitResult = Result.Error(e))
            }
        }
    }

    fun saveOrUpdateItem(text: String) {
        viewModelScope.launch {
            Log.d(TAG, "saveOrUpdateItem...")
            try {
                uiState = uiState.copy(submitResult = Result.Loading)
                val item = uiState.item.copy(task = text)
                val savedItem: Todo = if (itemId == null) {
                    itemRepository.save(item)
                } else {
                    itemRepository.update(item)
                }
                Log.d(TAG, "saveOrUpdateItem succeeded")
                uiState = uiState.copy(submitResult = Result.Success(savedItem))
            } catch (e: Exception) {
                Log.d(TAG, "saveOrUpdateItem failed")
                uiState = uiState.copy(submitResult = Result.Error(e))
            }
        }
    }

    companion object {
        fun Factory(itemId: String?): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyApplication
                ItemViewModel(itemId, app.container.itemRepository)
            }
        }
    }
}
