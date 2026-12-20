/*
 * SPDX-FileCopyrightText: crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.crdroid.sandbox.ui

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppEntry(
    val packageName: String,
    val label: String,
    val icon: Drawable,
    val isSystem: Boolean,
    val userId: Int = 0,
    val isClone: Boolean = false,
)

// Every installed app except resource overlays
@Composable
fun rememberAppList(): State<List<AppEntry>> {
    val context = LocalContext.current
    val state = remember { mutableStateOf<List<AppEntry>>(emptyList()) }

    LaunchedEffect(Unit) {
        state.value = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            pm.getInstalledApplications(PackageManager.GET_META_DATA).mapNotNull { info ->
                if (info.isResourceOverlay) return@mapNotNull null
                val icon = try {
                    info.loadIcon(pm)
                } catch (e: RuntimeException) {
                    null
                } ?: return@mapNotNull null
                val label = try {
                    info.loadLabel(pm)?.toString() ?: info.packageName
                } catch (e: RuntimeException) {
                    info.packageName
                }
                AppEntry(
                    packageName = info.packageName,
                    label = label,
                    icon = icon,
                    isSystem = info.flags and ApplicationInfo.FLAG_SYSTEM != 0,
                )
            }.sortedBy { it.label.lowercase() }
        }
    }

    return state
}

@Composable
fun ObserveSecureSetting(key: String, onChange: () -> Unit) {
    val context = LocalContext.current
    val callback by rememberUpdatedState(onChange)
    DisposableEffect(context, key) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                callback()
            }
        }
        context.contentResolver.registerContentObserver(
            Settings.Secure.getUriFor(key), false, observer
        )
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
}
