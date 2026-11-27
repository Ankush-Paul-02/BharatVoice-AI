package com.bharatvoice.ai.core.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

object PermissionHelper {
    const val RECORD_AUDIO_PERMISSION: String = Manifest.permission.RECORD_AUDIO
    const val READ_CONTACTS_PERMISSION: String = Manifest.permission.READ_CONTACTS
    const val READ_SMS_PERMISSION: String = Manifest.permission.READ_SMS

    fun hasMicrophonePermission(context: Context): Boolean =
        hasPermission(context, RECORD_AUDIO_PERMISSION)

    fun hasContactsPermission(context: Context): Boolean =
        hasPermission(context, READ_CONTACTS_PERMISSION)

    fun hasSmsPermission(context: Context): Boolean =
        hasPermission(context, READ_SMS_PERMISSION)

    private fun hasPermission(context: Context, permission: String): Boolean {
        return runCatching {
            ContextCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
    }
}
