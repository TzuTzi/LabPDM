package com.example.labpdm.core

import android.content.Context
import androidx.compose.runtime.mutableStateOf

// keeps the token between app starts; the UI recomposes when it changes
class TokenStore(context: Context) {
    private val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
    private val state = mutableStateOf(prefs.getString("token", null))

    var token: String?
        get() = state.value
        set(value) {
            prefs.edit().putString("token", value).apply()
            state.value = value
        }
}
