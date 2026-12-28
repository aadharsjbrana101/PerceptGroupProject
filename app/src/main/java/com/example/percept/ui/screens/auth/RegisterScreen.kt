package com.example.percept.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.percept.model.AuthUiState
import com.example.percept.ui.components.PerceptBackground
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptGradientButton
import com.example.percept.ui.components.PerceptTextField
import com.example.percept.ui.components.PerceptTopBar
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.CyanPurpleGradient
import com.example.percept.ui.theme.ErrorBorder
import com.example.percept.ui.theme.ErrorRed
import com.example.percept.ui.theme.ErrorSurface
import com.example.percept.ui.theme.PerceptTheme
import com.example.percept.ui.theme.TextPrimary
import com.example.percept.ui.theme.TextSecondary
import com.example.percept.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onBackToLogin: () -> Unit
) {
    val authState by authViewModel.authState.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { authViewModel.clearState() }
    }

    RegisterScreenContent(
        authState = authState,
        onRegister = { fullName, email, cohort, password, confirmPassword ->
            authViewModel.register(
                fullName = fullName,
                email = email,
                cohort = cohort,
                password = password,
                confirmPassword = confirmPassword,
                onSuccess = onRegisterSuccess
            )
        },
        onBackToLogin = onBackToLogin
    )
}

@Composable
private fun RegisterScreenContent(
    authState: AuthUiState,
    onRegister: (
        fullName: String,
        email: String,
        cohort: String,
        password: String,
        confirmPassword: String
    ) -> Unit,
    onBackToLogin: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var cohort by remember { mutableStateOf("Undergraduate Computing • Class of 2026") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    PerceptBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            PerceptTopBar(
                title = "Student Registration",
                subtitle = "PERCEPT ONBOARDING",
                showBackButton = true,
                onBackClick = onBackToLogin
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Initialize Your Lab Profile",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Create your Percept student credentials to begin cognitive experiments.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(18.dp))

                PerceptCard(modifier = Modifier.fillMaxWidth()) {
                    PerceptTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = "Full Name",
                        placeholder = "Alex Chen",
                        leadingIcon = Icons.Rounded.Person
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    PerceptTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "University Email",
                        placeholder = "student@university.edu",
                        leadingIcon = Icons.Rounded.Email,
                        keyboardType = KeyboardType.Email
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    PerceptTextField(
                        value = cohort,
                        onValueChange = { cohort = it },
                        label = "Academic Cohort",
                        placeholder = "Undergraduate Computing • Class of 2026",
                        leadingIcon = Icons.Rounded.School
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    PerceptTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Password",
                        placeholder = "Minimum 6 characters",
                        leadingIcon = Icons.Rounded.Lock,
                        isPassword = true,
                        keyboardType = KeyboardType.Password
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    PerceptTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = "Confirm Password",
                        placeholder = "Re-enter password",
                        leadingIcon = Icons.Rounded.Lock,
                        isPassword = true,
                        keyboardType = KeyboardType.Password
                    )

                    if (authState is AuthUiState.Error) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = authState.message,
                            style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ErrorSurface)
                                .border(1.dp, ErrorBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    PerceptGradientButton(
                        text = "CREATE STUDENT ACCOUNT",
                        brush = CyanPurpleGradient,
                        textColor = TextPrimary,
                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        isLoading = authState is AuthUiState.Loading,
                        onClick = {
                            onRegister(fullName, email, cohort, password, confirmPassword)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Already registered?",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sign In",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = CyanPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onBackToLogin)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenPreview() {
    PerceptTheme {
        RegisterScreenContent(
            authState = AuthUiState.Idle,
            onRegister = { _, _, _, _, _ -> },
            onBackToLogin = {}
        )
    }
}
