package com.example.labpdm.todo.data

import android.util.Log
import com.example.labpdm.core.Result
import com.example.labpdm.core.TAG
import com.example.labpdm.todo.data.remote.ItemService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ItemRepository(private val itemService: ItemService) {
    // replaced, never mutated, so the UI notices every change
    private var cachedItems: List<Todo> = emptyList()

    init {
        Log.d(TAG, "init")
    }

    fun loadAll(): Flow<Result<List<Todo>>> = flow {
        Log.d(TAG, "loadAll started")
        emit(Result.Loading)
        if (cachedItems.isNotEmpty()) {
            Log.d(TAG, "loadAll emit cached items")
            emit(Result.Success(cachedItems))
        }
        while (true) {
            val result: Result<List<Todo>> = try {
                cachedItems = fetchAll()
                Result.Success(cachedItems)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.Error(e)
            }
            emit(result)
            delay(5000)
        }
    }

    private suspend fun fetchAll(): List<Todo> {
        val items = mutableListOf<Todo>()
        var page = 1
        do {
            val response = itemService.find(page = page++, limit = 50) // 50 is the server maximum
            items += response.items
        } while (response.hasMore)
        return items.distinctBy { it.id }
    }

    suspend fun load(itemId: String): Todo {
        Log.d(TAG, "load $itemId")
        return itemService.read(itemId)
    }

    suspend fun update(item: Todo): Todo {
        Log.d(TAG, "update $item")
        val updatedItem = itemService.update(requireNotNull(item.id), item)
        cachedItems = cachedItems.map { if (it.id == updatedItem.id) updatedItem else it }
        return updatedItem
    }

    suspend fun save(item: Todo): Todo {
        Log.d(TAG, "save $item")
        val createdItem = itemService.create(item)
        cachedItems = listOf(createdItem) + cachedItems.filter { it.id != createdItem.id }
        return createdItem
    }

    fun getItem(itemId: String?): Todo? = cachedItems.find { it.id == itemId }

    // the next user must not see the previous user's items
    fun clearCache() {
        cachedItems = emptyList()
    }
}
