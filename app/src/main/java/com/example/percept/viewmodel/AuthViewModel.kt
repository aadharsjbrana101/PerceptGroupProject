package com.example.percept.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.percept.model.AuthUiState
import com.example.percept.model.AuthUser
import com.example.percept.repository.AppContainer
import com.example.percept.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    val currentUser: StateFlow<AuthUser?> = authRepository.currentUser

    private val _authState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    fun clearState() {
        _authState.value = AuthUiState.Idle
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _authState.value = AuthUiState.Error("Enter a valid student email address.")
            return
        }
        if (password.length < 6) {
            _authState.value = AuthUiState.Error("Password must be at least 6 characters.")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            authRepository.login(cleanEmail, password)
                .onSuccess {
                    _authState.value = AuthUiState.Success("Authenticated as ${it.fullName}")
                    onSuccess()
                }
                .onFailure { error ->
                    _authState.value = AuthUiState.Error(error.message ?: "Unable to sign in.")
                }
        }
    }

    fun register(
        fullName: String,
        email: String,
        cohort: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()

        if (cleanName.length < 2) {
            _authState.value = AuthUiState.Error("Please enter your full name.")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _authState.value = AuthUiState.Error("Enter a valid student email address.")
            return
        }
        if (password.length < 6) {
            _authState.value = AuthUiState.Error("Password must be at least 6 characters.")
            return
        }
        if (password != confirmPassword) {
            _authState.value = AuthUiState.Error("Passwords do not match.")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            authRepository.register(cleanName, cleanEmail, cohort, password)
                .onSuccess {
                    _authState.value = AuthUiState.Success("Welcome to Percept, ${it.fullName}!")
                    onSuccess()
                }
                .onFailure { error ->
                    _authState.value = AuthUiState.Error(error.message ?: "Registration failed.")
                }
        }
    }

    fun sendPasswordReset(email: String) {
        val cleanEmail = email.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _authState.value = AuthUiState.Error("Enter a valid registered email address.")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            authRepository.sendPasswordReset(cleanEmail)
                .onSuccess { message ->
                    _authState.value = AuthUiState.Success(message)
                }
                .onFailure { error ->
                    _authState.value = AuthUiState.Error(
                        error.message ?: "Failed to dispatch reset email."
                    )
                }
        }
    }

    fun continueAsQuickStart() {
        authRepository.continueAsQuickStart()
        _authState.value = AuthUiState.Idle
    }

    fun logout() {
        authRepository.logout()
        _authState.value = AuthUiState.Idle
    }
}
