package com.example.labpdm.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.labpdm.core.Result
import com.example.labpdm.core.userMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen() {
    val loginViewModel = viewModel<LoginViewModel>(factory = LoginViewModel.Factory)
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val result = loginViewModel.result
    val canSubmit = username.isNotBlank() && password.isNotEmpty() && result !is Result.Loading

    Scaffold(topBar = { TopAppBar(title = { Text("Login") }) }) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            TextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { loginViewModel.submit(username, password, isSignup = false) },
                enabled = canSubmit
            ) { Text("Log in") }
            TextButton(
                onClick = { loginViewModel.submit(username, password, isSignup = true) },
                enabled = canSubmit
            ) { Text("Create account") }
            if (result is Result.Loading) LinearProgressIndicator()
            if (result is Result.Error) Text(result.exception?.userMessage() ?: "Login failed")
        }
    }
}
