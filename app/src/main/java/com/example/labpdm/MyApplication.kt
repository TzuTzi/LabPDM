package com.example.labpdm

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.labpdm.auth.AuthService
import com.example.labpdm.core.Api
import com.example.labpdm.core.AppPreferences
import com.example.labpdm.core.NetworkMonitor
import com.example.labpdm.core.TokenStore
import com.example.labpdm.sync.SyncWorker
import com.example.labpdm.todo.data.ItemRepository
import com.example.labpdm.todo.data.local.AppDatabase
import com.example.labpdm.todo.data.remote.ItemService

class MyApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(private val context: Context) {
    private val preferences = AppPreferences(context)

    val tokenStore = TokenStore(preferences)

    val networkMonitor = NetworkMonitor(context)

    init {
        Api.tokenStore = tokenStore
    }

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "labpdm.db").build()
    }

    val authService: AuthService by lazy {
        Api.retrofit.create(AuthService::class.java)
    }

    val itemRepository: ItemRepository by lazy {
        ItemRepository(
            itemService = Api.retrofit.create(ItemService::class.java),
            dao = database.todoDao(),
            preferences = preferences,
            scheduleSync = {
                SyncWorker.syncNow(context, savedOffline = !networkMonitor.isOnlineNow())
            }
        )
    }

    fun logout() {
        tokenStore.token = null
    }

    // after logout: no more background work, and no to-dos of the old user on the phone
    suspend fun clearUserData() {
        SyncWorker.cancelAll(context)
        itemRepository.clearLocalData()
    }
}
