package com.bharatvoice.ai.core.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

object PermissionHelper {
    const val RECORD_AUDIO_PERMISSION: String = Manifest.permission.RECORD_AUDIO

    fun hasMicrophonePermission(context: Context): Boolean {
        return runCatching {
            ContextCompat.checkSelfPermission(
                context,
                RECORD_AUDIO_PERMISSION
            ) == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
    }
}
