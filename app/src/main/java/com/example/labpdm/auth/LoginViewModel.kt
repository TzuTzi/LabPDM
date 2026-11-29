package com.example.labpdm.auth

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
import com.example.labpdm.core.TokenStore
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authService: AuthService,
    private val tokenStore: TokenStore
) : ViewModel() {
    var result: Result<Unit>? by mutableStateOf(null)
        private set

    fun submit(username: String, password: String, isSignup: Boolean) {
        if (result is Result.Loading) return
        result = Result.Loading
        viewModelScope.launch {
            result = try {
                val credentials = Credentials(username.trim(), password)
                val response =
                    if (isSignup) authService.signup(credentials) else authService.login(credentials)
                tokenStore.token = response.token
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyApplication
                LoginViewModel(app.container.authService, app.container.tokenStore)
            }
        }
    }
}
