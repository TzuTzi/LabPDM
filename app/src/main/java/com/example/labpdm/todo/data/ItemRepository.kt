package com.example.labpdm.todo.data

import android.util.Log
import com.example.labpdm.core.AppPreferences
import com.example.labpdm.core.TAG
import com.example.labpdm.todo.data.local.LOCAL_ID_PREFIX
import com.example.labpdm.todo.data.local.SyncState
import com.example.labpdm.todo.data.local.TodoDao
import com.example.labpdm.todo.data.local.TodoEntity
import com.example.labpdm.todo.data.local.toEntity
import com.example.labpdm.todo.data.local.toTodo
import com.example.labpdm.todo.data.remote.ItemService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import java.util.UUID

data class PushResult(val synced: Int = 0, val conflicts: Int = 0, val failed: Int = 0)

data class RefreshResult(val newItems: Int = 0)

// The Room database is the source of truth: the screens only read from it. Changes are written
// there first and sent to the server later, so the app also works without a connection.
class ItemRepository(
    private val itemService: ItemService,
    private val dao: TodoDao,
    private val preferences: AppPreferences,
    private val scheduleSync: () -> Unit,
) {
    // sending changes and reading the server list never run at the same time
    private val mutex = Mutex()

    val items: Flow<List<TodoEntity>> = dao.observeAll()
    val lastSync: Flow<Long?> = preferences.lastSync

    init {
        Log.d(TAG, "init")
    }

    suspend fun getItem(itemId: String): Todo? = dao.get(itemId)?.toTodo()

    // for a to-do that is not in the database yet
    suspend fun load(itemId: String): Todo {
        Log.d(TAG, "load $itemId")
        val todo = itemService.read(itemId)
        dao.insertIgnore(listOf(todo.toEntity(SyncState.SYNCED)))
        return todo
    }

    suspend fun save(item: Todo): Todo {
        Log.d(TAG, "save $item")
        // the server uses clientId to recognise a to-do that is sent twice
        val clientId = UUID.randomUUID().toString()
        val created = item.copy(
            id = "$LOCAL_ID_PREFIX${System.currentTimeMillis()}-$clientId",
            clientId = clientId,
            version = 0
        )
        dao.upsert(created.toEntity(SyncState.PENDING_CREATE))
        scheduleSync()
        return created
    }

    suspend fun update(item: Todo): Todo {
        Log.d(TAG, "update $item")
        val id = requireNotNull(item.id)
        // The sync may have given a local to-do its real id while the screen was open.
        val existing = dao.get(id) ?: item.clientId?.let { dao.getByClientId(it) }
        val updated = if (existing == null) item else item.copy(id = existing.id, version = existing.version)
        val state = if (updated.id!!.startsWith(LOCAL_ID_PREFIX)) SyncState.PENDING_CREATE
        else SyncState.PENDING_UPDATE
        dao.upsert(updated.toEntity(state))
        scheduleSync()
        return updated
    }

    // sends what was changed on the phone to the server
    suspend fun pushPending(): PushResult = mutex.withLock {
        var synced = 0
        var conflicts = 0
        var failed = 0
        for (entity in dao.pending()) {
            try {
                if (entity.syncState == SyncState.PENDING_CREATE) {
                    val created = itemService.create(entity.toTodo().copy(id = null))
                    afterPush(entity, created)
                } else {
                    afterPush(entity, itemService.update(entity.id, entity.toTodo()))
                }
                synced++
            } catch (e: HttpException) {
                when (e.code()) {
                    // The server has a newer version, or no longer has the to-do. Marking it as
                    // synced lets the next refresh replace it with the server's copy.
                    404, 409 -> {
                        dao.setState(entity.id, SyncState.SYNCED)
                        conflicts++
                    }
                    in 400..499 -> {
                        if (e.code() == 401) throw e
                        dao.setState(entity.id, SyncState.FAILED)
                        failed++
                    }
                    else -> throw e // server problem: try again later
                }
            }
        }
        PushResult(synced, conflicts, failed)
    }

    // The to-do may have been edited while it was being sent. Then the edit is kept and sent
    // again, on top of the version the server just made.
    private suspend fun afterPush(sent: TodoEntity, fromServer: Todo) {
        val current = dao.get(sent.id)
        val result = if (current == null || current == sent) {
            fromServer.toEntity(SyncState.SYNCED)
        } else {
            current.copy(
                id = requireNotNull(fromServer.id),
                version = fromServer.version,
                syncState = SyncState.PENDING_UPDATE
            )
        }
        dao.replaceId(sent.id, result)
        if (current != null && current != sent) scheduleSync()
    }

    // reads every page of the server list into the database
    suspend fun refresh(): RefreshResult = mutex.withLock {
        val server = fetchAll().filter { it.id != null }.map { it.toEntity(SyncState.SYNCED) }
        val firstSync = preferences.lastSync.first() == null
        val known = dao.allIds().toSet()
        // on the very first sync everything is new, which is not worth telling the user
        val newItems = if (firstSync) 0 else server.count { it.id !in known }
        dao.replaceSynced(server)
        preferences.setLastSync(System.currentTimeMillis())
        RefreshResult(newItems)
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

    // the next user must not see the previous user's to-dos
    suspend fun clearLocalData() {
        dao.deleteAll()
        preferences.setLastSync(null)
    }
}
