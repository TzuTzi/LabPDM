package com.example.labpdm.core

import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

// The token is kept in DataStore. It is also held in memory, because the network layer and
// the UI need it at once, and the UI recomposes when it changes.
class TokenStore(private val preferences: AppPreferences) {
    // one at a time, so a quick login and logout are saved in the right order
    @OptIn(ExperimentalCoroutinesApi::class)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))

    // read once at start, so the first screen is right
    private val state = mutableStateOf(runBlocking { preferences.token.first() })

    var token: String?
        get() = state.value
        set(value) {
            state.value = value
            scope.launch { preferences.setToken(value) }
        }
}
