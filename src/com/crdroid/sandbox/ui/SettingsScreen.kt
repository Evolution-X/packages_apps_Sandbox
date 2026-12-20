/*
 * Copyright (C) 2025-2026 AxionOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.crdroid.sandbox.ui

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Pattern
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsBackupRestore
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.crdroid.sandbox.R
import com.crdroid.sandbox.security.LockedAppBehavior
import com.crdroid.sandbox.security.PrivateSectionBehavior
import com.crdroid.sandbox.security.SecurityType
import com.crdroid.sandbox.ui.components.BasePreference
import com.crdroid.sandbox.ui.components.ClickablePreference
import com.crdroid.sandbox.ui.components.ListPreference
import com.crdroid.sandbox.ui.components.PreferenceGroup
import com.crdroid.sandbox.ui.components.SettingsList
import com.crdroid.sandbox.ui.components.SettingsScaffold
import com.crdroid.sandbox.ui.components.SwitchPreference

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentSecurityType: SecurityType,
    currentLockedAppBehavior: LockedAppBehavior,
    currentLockedAppTimeout: Int,
    currentPrivateBehavior: PrivateSectionBehavior,
    currentPrivateTimeout: Int,
    isBiometricAvailable: Boolean,
    isBiometricEnabled: Boolean,
    isPreferBiometric: Boolean,
    hasSecurityQuestion: Boolean,
    onBackClick: () -> Unit,
    onChangeSecurityType: (SecurityType) -> Unit,
    onChangeLockedAppBehavior: (LockedAppBehavior) -> Unit,
    onChangeLockedAppTimeout: (Int) -> Unit,
    onChangePrivateBehavior: (PrivateSectionBehavior) -> Unit,
    onChangePrivateTimeout: (Int) -> Unit,
    onChangeBiometricEnabled: (Boolean) -> Unit,
    onChangePreferBiometric: (Boolean) -> Unit,
    onSetupRecovery: () -> Unit,
    onForgotPassword: () -> Unit,
    onBackupAppList: () -> Unit,
    onRestoreAppList: () -> Unit
) {
    val timeoutOptions = listOf(
        15 to stringResource(R.string.timeout_15s),
        30 to stringResource(R.string.timeout_30s),
        60 to stringResource(R.string.timeout_60s),
        120 to stringResource(R.string.timeout_120s),
        300 to stringResource(R.string.timeout_300s)
    )

    SettingsScaffold(
        title = stringResource(R.string.settings_title),
        onBack = onBackClick
    ) { paddingValues ->
        SettingsList(paddingValues) {
            item {
                SecuritySection(
                    currentSecurityType = currentSecurityType,
                    onChangeSecurityType = onChangeSecurityType
                )
            }

            if (isBiometricAvailable) {
                item {
                    BiometricsSection(
                        isBiometricEnabled = isBiometricEnabled,
                        isPreferBiometric = isPreferBiometric,
                        onChangeBiometricEnabled = onChangeBiometricEnabled,
                        onChangePreferBiometric = onChangePreferBiometric
                    )
                }
            }

            if (currentSecurityType != SecurityType.NONE) {
                item {
                    RecoverySection(
                        hasSecurityQuestion = hasSecurityQuestion,
                        onSetupRecovery = onSetupRecovery,
                        onForgotPassword = onForgotPassword
                    )
                }
            }

            item {
                LockedAppBehaviorSection(
                    currentBehavior = currentLockedAppBehavior,
                    currentTimeout = currentLockedAppTimeout,
                    timeoutOptions = timeoutOptions,
                    onChangeBehavior = onChangeLockedAppBehavior,
                    onChangeTimeout = onChangeLockedAppTimeout
                )
            }

            item {
                PrivateSectionBehaviorSection(
                    currentBehavior = currentPrivateBehavior,
                    currentTimeout = currentPrivateTimeout,
                    timeoutOptions = timeoutOptions,
                    onChangeBehavior = onChangePrivateBehavior,
                    onChangeTimeout = onChangePrivateTimeout
                )
            }

            item {
                BackupRestoreSection(
                    onBackup = onBackupAppList,
                    onRestore = onRestoreAppList
                )
            }

            item { AboutSection() }
        }
    }
}

@Composable
private fun BackupRestoreSection(
    onBackup: () -> Unit,
    onRestore: () -> Unit
) {
    PreferenceGroup(title = stringResource(R.string.settings_backup_title)) {
        item {
            ClickablePreference(
                title = stringResource(R.string.settings_backup_applist),
                summary = stringResource(R.string.settings_backup_applist_summary),
                icon = Icons.Rounded.Backup,
                onClick = onBackup
            )
        }
        item {
            ClickablePreference(
                title = stringResource(R.string.settings_restore_applist),
                summary = stringResource(R.string.settings_restore_applist_summary),
                icon = Icons.Rounded.SettingsBackupRestore,
                onClick = onRestore
            )
        }
    }
}

@Composable
private fun SecuritySection(
    currentSecurityType: SecurityType,
    onChangeSecurityType: (SecurityType) -> Unit
) {
    val lockTypeSummary = when (currentSecurityType) {
        SecurityType.PIN -> stringResource(R.string.settings_lock_type_pin)
        SecurityType.PASSWORD -> stringResource(R.string.settings_lock_type_password)
        SecurityType.PATTERN -> stringResource(R.string.settings_lock_type_pattern)
        SecurityType.NONE -> stringResource(R.string.settings_lock_type_none)
    }

    val lockTypeIcon = when (currentSecurityType) {
        SecurityType.PIN -> Icons.Rounded.Pin
        SecurityType.PASSWORD -> Icons.Rounded.Password
        SecurityType.PATTERN -> Icons.Rounded.Pattern
        SecurityType.NONE -> Icons.Rounded.Lock
    }

    PreferenceGroup(title = stringResource(R.string.settings_security_title)) {
        item {
            BasePreference(
                title = stringResource(R.string.settings_current_lock_type),
                summary = lockTypeSummary,
                icon = lockTypeIcon,
            )
        }
        item {
            LockTypePreference(
                title = stringResource(R.string.settings_use_pin),
                summary = stringResource(R.string.settings_use_pin_summary),
                icon = Icons.Rounded.Pin,
                selected = currentSecurityType == SecurityType.PIN,
                onClick = { onChangeSecurityType(SecurityType.PIN) }
            )
        }
        item {
            LockTypePreference(
                title = stringResource(R.string.settings_use_password),
                summary = stringResource(R.string.settings_use_password_summary),
                icon = Icons.Rounded.Password,
                selected = currentSecurityType == SecurityType.PASSWORD,
                onClick = { onChangeSecurityType(SecurityType.PASSWORD) }
            )
        }
        item {
            LockTypePreference(
                title = stringResource(R.string.settings_use_pattern),
                summary = stringResource(R.string.settings_use_pattern_summary),
                icon = Icons.Rounded.Pattern,
                selected = currentSecurityType == SecurityType.PATTERN,
                onClick = { onChangeSecurityType(SecurityType.PATTERN) }
            )
        }
    }
}

@Composable
private fun LockTypePreference(
    title: String,
    summary: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val check: (@Composable () -> Unit)? = if (selected) {
        {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    } else {
        null
    }
    ClickablePreference(
        title = title,
        summary = summary,
        icon = icon,
        onClick = onClick,
        widget = check
    )
}

@Composable
private fun BiometricsSection(
    isBiometricEnabled: Boolean,
    isPreferBiometric: Boolean,
    onChangeBiometricEnabled: (Boolean) -> Unit,
    onChangePreferBiometric: (Boolean) -> Unit
) {
    PreferenceGroup(title = stringResource(R.string.settings_biometrics_title)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.settings_biometric_unlock),
                summary = stringResource(R.string.settings_biometric_unlock_summary),
                checked = isBiometricEnabled,
                onCheckedChange = onChangeBiometricEnabled,
                icon = Icons.Rounded.Fingerprint
            )
        }
        if (isBiometricEnabled) {
            item {
                SwitchPreference(
                    title = stringResource(R.string.settings_auto_biometric),
                    summary = stringResource(R.string.settings_auto_biometric_summary),
                    checked = isPreferBiometric,
                    onCheckedChange = onChangePreferBiometric,
                    icon = Icons.Rounded.AutoMode
                )
            }
        }
    }
}

@Composable
private fun RecoverySection(
    hasSecurityQuestion: Boolean,
    onSetupRecovery: () -> Unit,
    onForgotPassword: () -> Unit
) {
    PreferenceGroup(title = stringResource(R.string.settings_recovery_title)) {
        item {
            if (hasSecurityQuestion) {
                ClickablePreference(
                    title = stringResource(R.string.settings_forgot_password),
                    summary = stringResource(R.string.settings_forgot_password_summary),
                    icon = Icons.Rounded.LockReset,
                    onClick = onForgotPassword
                )
            } else {
                ClickablePreference(
                    title = stringResource(R.string.settings_setup_question),
                    summary = stringResource(R.string.settings_setup_question_summary),
                    icon = Icons.AutoMirrored.Rounded.Help,
                    onClick = onSetupRecovery
                )
            }
        }
    }
}

@Composable
private fun LockedAppBehaviorSection(
    currentBehavior: LockedAppBehavior,
    currentTimeout: Int,
    timeoutOptions: List<Pair<Int, String>>,
    onChangeBehavior: (LockedAppBehavior) -> Unit,
    onChangeTimeout: (Int) -> Unit
) {
    val behaviorOptions = listOf(
        LockedAppBehavior.ON_LEAVE to stringResource(R.string.settings_behavior_on_leave),
        LockedAppBehavior.TIMEOUT to stringResource(R.string.settings_behavior_timeout),
        LockedAppBehavior.ON_SCREEN_OFF to stringResource(R.string.settings_behavior_screen_off),
        LockedAppBehavior.ON_KILL to stringResource(R.string.settings_behavior_on_kill)
    )

    PreferenceGroup(title = stringResource(R.string.settings_locked_behavior_title)) {
        item {
            ListPreference(
                title = stringResource(R.string.settings_locked_behavior_summary),
                icon = Icons.Rounded.LockClock,
                options = behaviorOptions,
                value = currentBehavior,
                onValueChange = onChangeBehavior
            )
        }
        if (currentBehavior == LockedAppBehavior.TIMEOUT) {
            item {
                ListPreference(
                    title = stringResource(R.string.settings_timeout_title),
                    summary = stringResource(R.string.settings_behavior_timeout_summary, currentTimeout),
                    icon = Icons.Rounded.Timer,
                    options = timeoutOptions,
                    value = currentTimeout,
                    onValueChange = onChangeTimeout
                )
            }
        }
    }
}

@Composable
private fun PrivateSectionBehaviorSection(
    currentBehavior: PrivateSectionBehavior,
    currentTimeout: Int,
    timeoutOptions: List<Pair<Int, String>>,
    onChangeBehavior: (PrivateSectionBehavior) -> Unit,
    onChangeTimeout: (Int) -> Unit
) {
    val behaviorOptions = listOf(
        PrivateSectionBehavior.ON_LEAVE to stringResource(R.string.settings_private_on_leave),
        PrivateSectionBehavior.TIMEOUT to stringResource(R.string.settings_private_timeout)
    )

    PreferenceGroup(title = stringResource(R.string.settings_private_behavior_title)) {
        item {
            ListPreference(
                title = stringResource(R.string.settings_private_behavior_summary),
                icon = Icons.Rounded.Security,
                options = behaviorOptions,
                value = currentBehavior,
                onValueChange = onChangeBehavior
            )
        }
        if (currentBehavior == PrivateSectionBehavior.TIMEOUT) {
            item {
                ListPreference(
                    title = stringResource(R.string.settings_timeout_title),
                    summary = stringResource(R.string.settings_private_timeout_summary, currentTimeout),
                    icon = Icons.Rounded.Timer,
                    options = timeoutOptions,
                    value = currentTimeout,
                    onValueChange = onChangeTimeout
                )
            }
        }
    }
}

@Composable
private fun AboutSection() {
    val context = LocalContext.current
    PreferenceGroup(title = stringResource(R.string.settings_about_title)) {
        item {
            ClickablePreference(
                title = stringResource(R.string.settings_version),
                summary = stringResource(R.string.settings_version_value),
                icon = Icons.Rounded.Info,
                widget = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/crdroidandroid/android_packages_apps_Sandbox"))
                    context.startActivity(intent)
                }
            )
        }
    }
}
