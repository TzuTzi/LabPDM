package com.example.labpdm

import android.app.Application
import com.example.labpdm.auth.AuthService
import com.example.labpdm.core.Api
import com.example.labpdm.core.TokenStore
import com.example.labpdm.todo.data.ItemRepository
import com.example.labpdm.todo.data.remote.ItemService

class MyApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(TokenStore(this))
    }
}

class AppContainer(val tokenStore: TokenStore) {
    init {
        Api.tokenStore = tokenStore
    }

    val authService: AuthService by lazy {
        Api.retrofit.create(AuthService::class.java)
    }

    val itemRepository: ItemRepository by lazy {
        ItemRepository(Api.retrofit.create(ItemService::class.java))
    }

    fun logout() {
        tokenStore.token = null
    }
}
