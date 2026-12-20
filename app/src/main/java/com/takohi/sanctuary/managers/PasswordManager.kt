package com.takohi.sanctuary.managers

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Base64
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import com.takohi.sanctuary.SanctuaryDeviceAdminReceiver
import java.security.SecureRandom

class PasswordManager(val context: Context) {
    private val preferences = PreferenceManager.getDefaultSharedPreferences(context)
    private val adminComponentName = SanctuaryDeviceAdminReceiver.componentName(context)
    private val devicePolicyManager = SanctuaryDeviceAdminReceiver.devicePolicyManager(context)

    val isPasswordSet: Boolean get() = preferences.getBoolean("password_set", false) && devicePolicyManager.isActivePasswordSufficient

    fun setResetPasswordToken() {
        // On Android 8+, set reset password token if not active
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) runCatching {
            if (!devicePolicyManager.isResetPasswordTokenActive(adminComponentName))
                devicePolicyManager.setResetPasswordToken(adminComponentName, getResetToken())
        }
    }

    fun changePassword() {
        preferences.edit {
            putBoolean("password_set", true)
        }

        // Android 7.1.0/7.1.1 ouvrent mal ACTION_SET_NEW_PASSWORD dans un profil : passer par les réglages de sécurité.
        val action = if (Build.VERSION.SDK_INT == Build.VERSION_CODES.N_MR1)
            android.provider.Settings.ACTION_SECURITY_SETTINGS else DevicePolicyManager.ACTION_SET_NEW_PASSWORD
        ContextCompat.startActivity(context, Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), null)
    }

    fun resetPassword(): Boolean = runCatching { resetPasswordUnsafe() }.getOrDefault(false)

    private fun resetPasswordUnsafe(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            devicePolicyManager.requiredPasswordComplexity = DevicePolicyManager.PASSWORD_COMPLEXITY_NONE
        else
            devicePolicyManager.setPasswordQuality(adminComponentName, DevicePolicyManager.PASSWORD_QUALITY_UNSPECIFIED)

        val r: Boolean = if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if(devicePolicyManager.isResetPasswordTokenActive(adminComponentName))
                devicePolicyManager.resetPasswordWithToken(adminComponentName, null, getResetToken(), 0)
            else {
                // Try to set again token
                setResetPasswordToken()
                false
            }
        } else
            false // Cannot for Android 7 or less

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            devicePolicyManager.requiredPasswordComplexity = DevicePolicyManager.PASSWORD_COMPLEXITY_LOW
        else
            devicePolicyManager.setPasswordQuality(adminComponentName, DevicePolicyManager.PASSWORD_QUALITY_SOMETHING)

        if(r) {
            preferences.edit {
                putBoolean("password_set", false)
            }
        }

        return r
    }

    private fun getResetToken(): ByteArray {
        return if(preferences.contains("password_reset_token"))
            Base64.decode(preferences.getString("password_reset_token", null), Base64.NO_WRAP)
        else {
            // Generate new token if not existing
            val token = generateResetPasswordToken()
            preferences.edit {
                putString("password_reset_token", Base64.encodeToString(token, Base64.NO_WRAP))
            }
            token
        }
    }

    private fun generateResetPasswordToken() = ByteArray(32).also { SecureRandom().nextBytes(it) }
}