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

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.ImeAction
import com.crdroid.sandbox.R
import com.crdroid.sandbox.security.SandboxSecurityManager
import com.crdroid.sandbox.ui.components.ListPreference
import com.crdroid.sandbox.ui.components.PreferenceGroup
import com.crdroid.sandbox.ui.components.SandboxButton
import com.crdroid.sandbox.ui.components.SandboxTextButton
import com.crdroid.sandbox.ui.components.SettingsList
import com.crdroid.sandbox.ui.components.SettingsScaffold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SecurityQuestionSetupScreen(
    onComplete: (question: String, answer: String) -> Unit,
    onSkip: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    var selectedQuestion by remember { mutableStateOf<String?>(null) }
    var answer by remember { mutableStateOf("") }
    val questionOptions = remember {
        SandboxSecurityManager.SECURITY_QUESTIONS.map { it to it }
    }

    SettingsScaffold(
        title = stringResource(R.string.recovery_title),
        onBack = onBack
    ) { paddingValues ->
        SettingsList(paddingValues) {
            item {
                Text(
                    text = stringResource(R.string.recovery_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                PreferenceGroup {
                    item {
                        ListPreference(
                            title = stringResource(R.string.recovery_question_label),
                            summary = selectedQuestion
                                ?: stringResource(R.string.recovery_question_placeholder),
                            icon = Icons.AutoMirrored.Rounded.Help,
                            options = questionOptions,
                            value = selectedQuestion.orEmpty(),
                            onValueChange = { selectedQuestion = it }
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it },
                    label = { Text(stringResource(R.string.recovery_answer_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = selectedQuestion != null,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    shape = MaterialTheme.shapes.large
                )
            }

            item {
                SandboxButton(
                    text = stringResource(R.string.action_continue),
                    onClick = {
                        selectedQuestion?.let { q ->
                            onComplete(q, answer)
                        }
                    },
                    enabled = selectedQuestion != null && answer.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                )
            }

            if (onSkip != null) {
                item {
                    SandboxTextButton(
                        onClick = onSkip,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = stringResource(R.string.action_skip))
                    }
                }
            }
        }
    }
}
