package com.example.data

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.ContextWrapper
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat

/**
 * Real Android Biometric / Device Credential authenticator using platform APIs
 * (zero extra dependencies, works seamlessly with Honor fingerprint / face / PIN).
 */
object BiometricAppLockHelper {

    fun findActivity(context: Context): Activity? {
        var ctx: Context? = context
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    fun authenticate(
        context: Context,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit,
    ) {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (km == null || !km.isKeyguardSecure) {
            // No fingerprint/PIN configured on device yet — unlock directly
            onSuccess()
            return
        }

        val activity = findActivity(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && activity != null) {
            runCatching {
                val prompt = BiometricPrompt.Builder(activity)
                    .setTitle(title)
                    .setSubtitle(subtitle)
                    .setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG or
                            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                            BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    )
                    .build()

                prompt.authenticate(
                    CancellationSignal(),
                    ContextCompat.getMainExecutor(activity),
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                            onSuccess()
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                            if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED &&
                                errorCode != BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                            ) {
                                onFailure(errString?.toString() ?: "Authentication canceled")
                            }
                        }

                        override fun onAuthenticationFailed() {
                            onFailure("Try again")
                        }
                    }
                )
            }.onFailure {
                onFailure("Biometric unavailable on this device")
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && activity != null) {
            runCatching {
                val prompt = BiometricPrompt.Builder(activity)
                    .setTitle(title)
                    .setSubtitle(subtitle)
                    .setNegativeButton("Cancel", ContextCompat.getMainExecutor(activity)) { _, _ -> }
                    .build()

                prompt.authenticate(
                    CancellationSignal(),
                    ContextCompat.getMainExecutor(activity),
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                            onSuccess()
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                            if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED) {
                                onFailure(errString?.toString() ?: "Authentication canceled")
                            }
                        }
                    }
                )
            }.onFailure {
                onFailure("Could not open biometric prompt")
            }
        } else {
            onFailure("Device biometric API unavailable")
        }
    }
}
