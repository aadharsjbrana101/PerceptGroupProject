package com.example.percept.ui.screens.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.percept.model.UserProfile
import com.example.percept.ui.components.PerceptBackground
import com.example.percept.ui.components.PerceptCard
import com.example.percept.ui.components.PerceptGradientButton
import com.example.percept.ui.components.PerceptOutlineButton
import com.example.percept.ui.components.PerceptTextField
import com.example.percept.ui.components.PerceptTopBar
import com.example.percept.ui.theme.CyanPrimary
import com.example.percept.ui.theme.PerceptTheme
import com.example.percept.viewmodel.ProfileViewModel

@Composable
fun EditProfileScreen(
    profileViewModel: ProfileViewModel,
    onNavigateBack: () -> Unit
) {
    val profile by profileViewModel.userProfile.collectAsStateWithLifecycle()

    EditProfileScreenContent(
        profile = profile,
        onSaveProfile = { fullName, cohort, researchTag ->
            profileViewModel.updateProfile(fullName, cohort, researchTag)
            onNavigateBack()
        },
        onNavigateBack = onNavigateBack
    )
}

@Composable
private fun EditProfileScreenContent(
    profile: UserProfile,
    onSaveProfile: (fullName: String, cohort: String, researchTag: String) -> Unit,
    onNavigateBack: () -> Unit
) {
    var fullName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var cohort by remember(profile.cohort) { mutableStateOf(profile.cohort) }
    var researchTag by remember(profile.researchTag) { mutableStateOf(profile.researchTag) }
    var validationError by remember { mutableStateOf<String?>(null) }

    PerceptBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            PerceptTopBar(
                title = "Edit Profile",
                subtitle = "STUDENT IDENTITY",
                showBackButton = true,
                onBackClick = onNavigateBack
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Update your student cohort and laboratory tag.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                PerceptCard(modifier = Modifier.fillMaxWidth()) {
                    PerceptTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            if (validationError != null) validationError = null
                        },
                        label = "Full Name",
                        placeholder = "Alex Chen",
                        leadingIcon = Icons.Rounded.Person
                    )

                    validationError?.let { error ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.error
                            )
                        )
                    }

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
                        value = researchTag,
                        onValueChange = { researchTag = it },
                        label = "Research Lab Tag",
                        placeholder = "Cognitive Neuroscience Lab",
                        leadingIcon = Icons.Rounded.Badge
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    PerceptGradientButton(
                        text = "SAVE PROFILE CHANGES",
                        leadingIcon = Icons.Rounded.Check,
                        onClick = {
                            val cleanName = fullName.trim()
                            if (cleanName.length < 2) {
                                validationError = "Display name must be at least 2 characters."
                            } else {
                                onSaveProfile(cleanName, cohort.trim(), researchTag.trim())
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    PerceptOutlineButton(
                        text = "Cancel",
                        contentColor = CyanPrimary,
                        onClick = onNavigateBack
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditProfileScreenPreview() {
    PerceptTheme {
        EditProfileScreenContent(
            profile = UserProfile(),
            onSaveProfile = { _, _, _ -> },
            onNavigateBack = {}
        )
    }
}
