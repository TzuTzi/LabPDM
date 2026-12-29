package com.example.labpdm.todo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.labpdm.todo.data.Todo

// whether the row matches the server
object SyncState {
    const val SYNCED = 0
    const val PENDING_CREATE = 1  // made on the phone, the server does not know it yet
    const val PENDING_UPDATE = 2  // changed on the phone, not sent yet
    const val FAILED = 3          // the server refused it
}

// To-dos made offline get an id starting with this, until the server gives them a real one.
const val LOCAL_ID_PREFIX = "local-"

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey val id: String,
    val task: String,
    val dueDate: String?,
    val version: Int,
    val done: Boolean,
    val latitude: Double?,
    val longitude: Double?,
    val clientId: String?,
    val syncState: Int = SyncState.SYNCED,
)

fun TodoEntity.toTodo() = Todo(
    id = id,
    task = task,
    dueDate = dueDate,
    version = version,
    done = done,
    latitude = latitude,
    longitude = longitude,
    clientId = clientId,
)

fun Todo.toEntity(syncState: Int) = TodoEntity(
    id = requireNotNull(id),
    task = task,
    dueDate = dueDate,
    version = version,
    done = done,
    latitude = latitude,
    longitude = longitude,
    clientId = clientId,
    syncState = syncState,
)
