package com.example.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.LanguageSwitcherChip
import com.example.ui.components.MintBackground
import com.example.ui.components.SkillFlexWordmark
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandVioletDeep
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestInk
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.SlateMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    language: AppLanguage,
    busy: Boolean,
    errorMessage: String?,
    owlPosition: Pair<Float, Float>,
    onMoveOwl: (Float, Float) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSignIn: (email: String, password: String) -> Unit,
    onRegisterStudent: (
        name: String,
        email: String,
        password: String,
        orgSlug: String,
        preferredLanguages: List<AppLanguage>,
        consentVideoRecording: Boolean,
        guardianName: String?,
        guardianEmail: String?,
    ) -> Unit,
) {
    var isSignUp by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var orgSlug by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var selectedLanguages by remember { mutableStateOf(setOf(AppLanguage.EN, AppLanguage.HI)) }
    var consentVideo by rememberSaveable { mutableStateOf(true) }
    var isUnder18 by rememberSaveable { mutableStateOf(false) }
    var guardianName by rememberSaveable { mutableStateOf("") }
    var guardianEmail by rememberSaveable { mutableStateOf("") }
    var localValidationError by remember { mutableStateOf<String?>(null) }

    MintBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LanguageSwitcherChip(
                        language = language,
                        onSelect = onSelectLanguage,
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SkillFlexWordmark(large = true)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = SkillFlexStrings.t("auth.tagline", language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                    )
                }

                // Segmented tab switch
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GlassSurface,
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        AuthModeTab(
                            label = SkillFlexStrings.t("auth.sign_in", language),
                            selected = !isSignUp,
                            onClick = {
                                isSignUp = false
                                localValidationError = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_signin"),
                        )
                        AuthModeTab(
                            label = SkillFlexStrings.t("auth.create_account", language),
                            selected = isSignUp,
                            onClick = {
                                isSignUp = true
                                localValidationError = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_signup"),
                        )
                    }
                }

                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (isSignUp) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it.take(100) },
                                label = { Text(SkillFlexStrings.t("auth.full_name", language)) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_name_input"),
                            )
                            OutlinedTextField(
                                value = orgSlug,
                                onValueChange = { orgSlug = it.take(40) },
                                label = { Text(SkillFlexStrings.t("auth.college_code", language)) },
                                supportingText = {
                                    Text(SkillFlexStrings.t("auth.college_hint", language))
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_org_input"),
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = SkillFlexStrings.t("auth.learn_in", language),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForestInk,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    AppLanguage.entries.forEach { langOption ->
                                        val isSelected = selectedLanguages.contains(langOption)
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                selectedLanguages = if (isSelected && selectedLanguages.size > 1) {
                                                    selectedLanguages - langOption
                                                } else {
                                                    selectedLanguages + langOption
                                                }
                                            },
                                            label = { Text(langOption.label) },
                                            leadingIcon = if (isSelected) {
                                                {
                                                    Icon(
                                                        imageVector = Icons.Filled.Check,
                                                        contentDescription = null,
                                                    )
                                                }
                                            } else {
                                                null
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = EmeraldTintSurface,
                                                selectedLabelColor = BrandVioletDeep,
                                                selectedLeadingIconColor = BrandVioletDeep,
                                            ),
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it.take(120) },
                            label = { Text(SkillFlexStrings.t("auth.email", language)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_input"),
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it.take(128) },
                            label = { Text(SkillFlexStrings.t("auth.password", language)) },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) {
                                            Icons.Filled.VisibilityOff
                                        } else {
                                            Icons.Filled.Visibility
                                        },
                                        contentDescription = SkillFlexStrings.t("auth.toggle_password", language),
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input"),
                        )

                        if (isSignUp) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { consentVideo = !consentVideo },
                            ) {
                                Checkbox(
                                    checked = consentVideo,
                                    onCheckedChange = { consentVideo = it },
                                )
                                Text(
                                    text = SkillFlexStrings.t("auth.consent", language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted,
                                    modifier = Modifier.padding(top = 10.dp),
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isUnder18 = !isUnder18 },
                            ) {
                                Checkbox(
                                    checked = isUnder18,
                                    onCheckedChange = { isUnder18 = it },
                                )
                                Text(
                                    text = SkillFlexStrings.t("auth.under_18", language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ForestInk,
                                )
                            }

                            if (isUnder18) {
                                OutlinedTextField(
                                    value = guardianName,
                                    onValueChange = { guardianName = it.take(100) },
                                    label = { Text(SkillFlexStrings.t("auth.guardian_name", language)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OutlinedTextField(
                                    value = guardianEmail,
                                    onValueChange = { guardianEmail = it.take(120) },
                                    label = { Text(SkillFlexStrings.t("auth.guardian_email", language)) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        val visibleError = localValidationError ?: errorMessage
                        if (!visibleError.isNullOrBlank()) {
                            ErrorBanner(message = visibleError)
                        }

                        EmeraldPrimaryButton(
                            text = when {
                                busy && !isSignUp -> SkillFlexStrings.t("auth.signing_in", language)
                                busy && isSignUp -> SkillFlexStrings.t("auth.creating", language)
                                isSignUp -> SkillFlexStrings.t("auth.create_account", language)
                                else -> SkillFlexStrings.t("auth.sign_in", language)
                            },
                            busy = busy,
                            onClick = {
                                localValidationError = null
                                val trimmedEmail = email.trim()
                                val looksLikeEmail = trimmedEmail.contains("@") &&
                                    trimmedEmail.substringAfter("@").contains(".") &&
                                    !trimmedEmail.any { it.isWhitespace() }
                                if (trimmedEmail.isBlank() || password.isBlank()) {
                                    localValidationError = SkillFlexStrings.t("auth.err_empty_credentials", language)
                                    return@EmeraldPrimaryButton
                                }
                                if (!looksLikeEmail) {
                                    localValidationError = SkillFlexStrings.t("auth.err_invalid_email", language)
                                    return@EmeraldPrimaryButton
                                }
                                if (!isSignUp) {
                                    onSignIn(trimmedEmail, password)
                                } else {
                                    if (name.trim().length < 2) {
                                        localValidationError = SkillFlexStrings.t("auth.err_name_short", language)
                                        return@EmeraldPrimaryButton
                                    }
                                    if (orgSlug.isBlank()) {
                                        localValidationError = SkillFlexStrings.t("auth.err_college_empty", language)
                                        return@EmeraldPrimaryButton
                                    }
                                    if (password.length < 8) {
                                        localValidationError = SkillFlexStrings.t("auth.err_password_short", language)
                                        return@EmeraldPrimaryButton
                                    }
                                    if (!consentVideo) {
                                        localValidationError = SkillFlexStrings.t("auth.err_consent_required", language)
                                        return@EmeraldPrimaryButton
                                    }
                                    if (isUnder18) {
                                        val gEmail = guardianEmail.trim()
                                        val validGuardianEmail = gEmail.contains("@") &&
                                            gEmail.substringAfter("@").contains(".") &&
                                            !gEmail.any { it.isWhitespace() }
                                        if (guardianName.trim().length < 2 || !validGuardianEmail) {
                                            localValidationError = SkillFlexStrings.t("auth.err_guardian_required", language)
                                            return@EmeraldPrimaryButton
                                        }
                                    }
                                    onRegisterStudent(
                                        name,
                                        trimmedEmail,
                                        password,
                                        orgSlug,
                                        selectedLanguages.toList(),
                                        consentVideo,
                                        if (isUnder18) guardianName else null,
                                        if (isUnder18) guardianEmail else null,
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_submit_button"),
                        )
                    }
                }

            }

            com.example.ui.components.StudyBuddyOverlay(
                currentRoute = "auth",
                isSignedIn = false,
                language = language,
                owlPosition = owlPosition,
                onMoveOwl = onMoveOwl,
            )
        }
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) BrandViolet else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else SlateMuted,
        )
    }
}
