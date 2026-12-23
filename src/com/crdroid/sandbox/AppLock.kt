/*
 * SPDX-FileCopyrightText: Evolution X
 * SPDX-License-Identifier: Apache-2.0
 */
package com.crdroid.sandbox

import android.app.AxSandboxManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.UserHandle
import android.util.Log

/**
 * Locks apps with the platform App Lock. The sandbox's own lock is only used for apps that the
 * platform does not support, or when it refuses to lock (such as with no screen lock set).
 */
object AppLock {
    private const val TAG = "SandboxAppLock"

    /** Whether the platform App Lock is enabled for the package. */
    fun isEnabled(context: Context, packageName: String, userId: Int): Boolean = try {
        packageManager(context, userId).isPackageAppLockEnabled(packageName)
    } catch (e: Exception) {
        Log.w(TAG, "Could not read the app lock state of $packageName", e)
        false
    }

    fun setLocked(
        context: Context,
        sandboxManager: AxSandboxManager,
        packageName: String,
        userId: Int,
        lock: Boolean,
    ) {
        val handled = setEnabled(context, packageName, userId, lock)
        // Never leave both locks on, the user would have to authenticate twice.
        if (lock && !handled) {
            sandboxManager.addLockedApp(packageName, userId)
        } else {
            sandboxManager.removeLockedApp(packageName, userId)
        }
    }

    private fun setEnabled(
        context: Context,
        packageName: String,
        userId: Int,
        enabled: Boolean,
    ): Boolean {
        if (isEnabled(context, packageName, userId) == enabled) return true
        return try {
            packageManager(context, userId).setPackageAppLockEnabled(packageName, enabled)
        } catch (e: Exception) {
            Log.w(TAG, "Could not set the app lock state of $packageName", e)
            false
        }
    }

    private fun packageManager(context: Context, userId: Int): PackageManager =
        if (userId == context.userId) {
            context.packageManager
        } else {
            context.createContextAsUser(UserHandle.of(userId), 0).packageManager
        }
}
