package com.example.percept.model

data class AuthUser(
    val uid: String,
    val fullName: String,
    val email: String,
    val cohort: String
)

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val message: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}
