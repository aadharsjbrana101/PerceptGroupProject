package com.example.percept.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.percept.model.AuthUiState
import com.example.percept.ui.components.PerceptBackground
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptGradientButton
import com.example.percept.ui.components.PerceptOutlineButton
import com.example.percept.ui.components.PerceptStatusPill
import com.example.percept.ui.components.PerceptTextField
import com.example.percept.ui.components.PerceptTopBar
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.ErrorBorder
import com.example.percept.ui.theme.ErrorRed
import com.example.percept.ui.theme.ErrorSurface
import com.example.percept.ui.theme.PerceptTheme
import com.example.percept.ui.theme.SuccessGreen
import com.example.percept.ui.theme.SuccessSurface
import com.example.percept.viewmodel.AuthViewModel

@Composable
fun ForgotPasswordScreen(
    authViewModel: AuthViewModel,
    onBackToLogin: () -> Unit
) {
    val authState by authViewModel.authState.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { authViewModel.clearState() }
    }

    ForgotPasswordScreenContent(
        authState = authState,
        onSendPasswordReset = { email -> authViewModel.sendPasswordReset(email) },
        onBackToLogin = onBackToLogin
    )
}

@Composable
private fun ForgotPasswordScreenContent(
    authState: AuthUiState,
    onSendPasswordReset: (String) -> Unit,
    onBackToLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }

    PerceptBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            PerceptTopBar(
                title = "Forgot Password",
                subtitle = "ACCOUNT RECOVERY",
                showBackButton = true,
                onBackClick = onBackToLogin
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                PerceptStatusPill(text = "SECURE CREDENTIAL RESET")

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Recover Lab Access",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Enter your registered student email address and we will send password reset instructions.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(20.dp))

                PerceptCard(modifier = Modifier.fillMaxWidth()) {
                    PerceptTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Registered Email",
                        placeholder = "alex.chen@student.university.edu",
                        leadingIcon = Icons.Rounded.Email,
                        keyboardType = KeyboardType.Email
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

                    if (authState is AuthUiState.Success) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SuccessSurface.copy(alpha = 0.65f))
                                .border(1.dp, SuccessGreen.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = SuccessGreen
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = authState.message,
                                style = MaterialTheme.typography.bodySmall.copy(color = SuccessGreen)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    PerceptGradientButton(
                        text = "SEND RESET LINK",
                        leadingIcon = Icons.Rounded.LockReset,
                        isLoading = authState is AuthUiState.Loading,
                        onClick = { onSendPasswordReset(email) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    PerceptOutlineButton(
                        text = "Back to Sign In",
                        onClick = onBackToLogin,
                        contentColor = CyanPrimary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ForgotPasswordScreenPreview() {
    PerceptTheme {
        ForgotPasswordScreenContent(
            authState = AuthUiState.Idle,
            onSendPasswordReset = {},
            onBackToLogin = {}
        )
    }
}
