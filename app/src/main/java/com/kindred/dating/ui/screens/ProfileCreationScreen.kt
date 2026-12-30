package com.kindred.dating.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kindred.dating.model.UserProfile
import com.kindred.dating.ui.theme.CoralPrimary

private val LOOKING_FOR_OPTIONS = listOf(
    "Long-term relationship",
    "Something casual",
    "Figuring it out",
    "New friends"
)

private val INTEREST_OPTIONS = listOf(
    "Coffee",
    "Travel",
    "Photography",
    "Running",
    "Live Music",
    "Cooking",
    "Reading",
    "Yoga",
    "Hiking",
    "Art",
    "Movies",
    "Foodie"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileCreationScreen(
    initialProfile: UserProfile,
    onComplete: (UserProfile) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var name by remember { mutableStateOf(initialProfile.name.ifBlank { "" }) }
    var age by remember { mutableIntStateOf(initialProfile.age.coerceIn(18, 65)) }
    var city by remember { mutableStateOf(initialProfile.city) }
    var occupation by remember { mutableStateOf(initialProfile.occupation) }
    var lookingFor by remember { mutableStateOf(initialProfile.lookingFor) }
    var bio by remember { mutableStateOf(initialProfile.bio) }
    var selectedInterests by remember { mutableStateOf(initialProfile.interests.toSet()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text(
                text = "Step $step of 3",
                style = MaterialTheme.typography.labelLarge,
                color = CoralPrimary,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { step / 3f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = CoralPrimary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                when (step) {
                    1 -> {
                        Text(
                            text = "Tell us about yourself",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "This helps us personalize your Kindred matches.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                errorMessage = null
                            },
                            label = { Text("First name") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Age: $age",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Slider(
                            value = age.toFloat(),
                            onValueChange = { age = it.toInt() },
                            valueRange = 18f..65f,
                            colors = SliderDefaults.colors(
                                thumbColor = CoralPrimary,
                                activeTrackColor = CoralPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = city,
                            onValueChange = {
                                city = it
                                errorMessage = null
                            },
                            label = { Text("City") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = occupation,
                            onValueChange = {
                                occupation = it
                                errorMessage = null
                            },
                            label = { Text("Occupation") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    2 -> {
                        Text(
                            text = "What are you looking for?",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LOOKING_FOR_OPTIONS.forEach { option ->
                                val selected = lookingFor == option
                                FilterChip(
                                    selected = selected,
                                    onClick = { lookingFor = option },
                                    label = { Text(option) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CoralPrimary.copy(alpha = 0.18f),
                                        selectedLabelColor = CoralPrimary
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Write a short bio",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = bio,
                            onValueChange = {
                                if (it.length <= 240) {
                                    bio = it
                                    errorMessage = null
                                }
                            },
                            label = { Text("About you") },
                            minLines = 4,
                            maxLines = 6,
                            supportingText = { Text("${bio.length}/240") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    3 -> {
                        Text(
                            text = "Pick your interests",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Select at least 3 interests to highlight on your profile.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            INTEREST_OPTIONS.forEach { interest ->
                                val selected = interest in selectedInterests
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedInterests = if (selected) {
                                            selectedInterests - interest
                                        } else {
                                            selectedInterests + interest
                                        }
                                        errorMessage = null
                                    },
                                    label = { Text(interest) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CoralPrimary.copy(alpha = 0.18f),
                                        selectedLabelColor = CoralPrimary
                                    )
                                )
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = {
                            errorMessage = null
                            step -= 1
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Back")
                    }
                }

                Button(
                    onClick = {
                        when (step) {
                            1 -> {
                                if (name.isBlank() || city.isBlank()) {
                                    errorMessage = "Please enter your name and city."
                                } else {
                                    errorMessage = null
                                    step = 2
                                }
                            }
                            2 -> {
                                if (bio.trim().length < 10) {
                                    errorMessage = "Please write at least 10 characters in your bio."
                                } else {
                                    errorMessage = null
                                    step = 3
                                }
                            }
                            3 -> {
                                if (selectedInterests.size < 3) {
                                    errorMessage = "Please select at least 3 interests."
                                } else {
                                    onComplete(
                                        initialProfile.copy(
                                            name = name.trim(),
                                            age = age,
                                            city = city.trim(),
                                            occupation = occupation.trim().ifBlank { "Member" },
                                            lookingFor = lookingFor,
                                            bio = bio.trim(),
                                            interests = selectedInterests.toList()
                                        )
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                ) {
                    Text(
                        text = if (step < 3) "Next" else "Finish & Discover",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
