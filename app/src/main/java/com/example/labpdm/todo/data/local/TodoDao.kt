package com.example.labpdm.todo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    // new to-dos from the phone first, then the newest from the server
    @Query(
        "SELECT * FROM todos " +
            "ORDER BY (syncState = 1) DESC, CAST(id AS INTEGER) DESC, id DESC"
    )
    fun observeAll(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE id = :id")
    suspend fun get(id: String): TodoEntity?

    @Query("SELECT * FROM todos WHERE clientId = :clientId LIMIT 1")
    suspend fun getByClientId(clientId: String): TodoEntity?

    @Query("SELECT id FROM todos")
    suspend fun allIds(): List<String>

    @Query("SELECT * FROM todos WHERE syncState IN (1, 2) ORDER BY id")
    suspend fun pending(): List<TodoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(todo: TodoEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(todos: List<TodoEntity>)

    @Query("DELETE FROM todos WHERE syncState = 0")
    suspend fun deleteSynced()

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun delete(id: String)

    @Query("UPDATE todos SET syncState = :state WHERE id = :id")
    suspend fun setState(id: String, state: Int)

    @Query("DELETE FROM todos")
    suspend fun deleteAll()

    // The server list replaces everything that was already synced. Rows with changes that
    // are still waiting keep their id, so the server copy is ignored for them.
    @Transaction
    suspend fun replaceSynced(todos: List<TodoEntity>) {
        deleteSynced()
        insertIgnore(todos)
    }

    @Transaction
    suspend fun replaceId(oldId: String, todo: TodoEntity) {
        delete(oldId)
        upsert(todo)
    }
}
