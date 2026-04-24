package com.projectmata.mobilebiometrics

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.fragment.app.FragmentActivity
import com.nativephp.mobile.bridge.BridgeFunction
import com.nativephp.mobile.bridge.BridgeResponse
import com.nativephp.mobile.bridge.BridgeError
import java.util.concurrent.Executor

class BiometricsPlugin {

    companion object {
        private fun makeError(code: String, message: String): BridgeError {
        val ctor = BridgeError::class.java.getDeclaredConstructor(
            String::class.java,
            String::class.java
        )
        ctor.isAccessible = true
        return ctor.newInstance(code, message)
    }

        private fun getExecutor(activity: FragmentActivity): Executor {
            return activity.mainExecutor
        }

        private fun biometricManager(activity: FragmentActivity): BiometricManager {
            return BiometricManager.from(activity)
        }

        private fun allowedAuthenticators(): Int {
            return BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        }
    }

    class IsAvailable(private val activity: FragmentActivity) : BridgeFunction {
        override fun execute(parameters: Map<String, Any>): Map<String, Any> {
            return try {
                val result = biometricManager(activity).canAuthenticate(allowedAuthenticators())

                BridgeResponse.success(
                    mapOf<String, Any>(
                        "success" to true,
                        "available" to (result == BiometricManager.BIOMETRIC_SUCCESS),
                        "status" to result
                    )
                )
            } catch (e: Exception) {
                BridgeResponse.error(
                    makeError("BIOMETRIC_CHECK_ERROR", e.message ?: "Failed to check biometric availability.")
                )
            }
        }
    }

    class GetTypes(private val activity: FragmentActivity) : BridgeFunction {
        override fun execute(parameters: Map<String, Any>): Map<String, Any> {
            return try {
                val manager = biometricManager(activity)
                val canAuth = manager.canAuthenticate(allowedAuthenticators())

                val types = mutableListOf<String>()

                if (canAuth == BiometricManager.BIOMETRIC_SUCCESS) {
                    types.add("biometric")
                }

                BridgeResponse.success(
                    mapOf<String, Any>(
                        "success" to true,
                        "available" to (canAuth == BiometricManager.BIOMETRIC_SUCCESS),
                        "types" to types
                    )
                )
            } catch (e: Exception) {
                BridgeResponse.error(
                    makeError("BIOMETRIC_TYPES_ERROR", e.message ?: "Failed to get biometric types.")
                )
            }
        }
    }

    class Authenticate(private val activity: FragmentActivity) : BridgeFunction {
        override fun execute(parameters: Map<String, Any>): Map<String, Any> {
            return try {
                val title = parameters["title"]?.toString()?.ifBlank { "Biometric Authentication" }
                    ?: "Biometric Authentication"
                val subtitle = parameters["subtitle"]?.toString() ?: ""
                val reason = parameters["reason"]?.toString()?.ifBlank { "Authenticate to continue" }
                    ?: "Authenticate to continue"
                val negativeButton = parameters["negativeButton"]?.toString()?.ifBlank { "Cancel" }
                    ?: "Cancel"

                val resultHolder = mutableMapOf<String, Any>(
                    "success" to false,
                    "authenticated" to false,
                    "message" to "Authentication did not complete."
                )

                val latch = Object()
                var finished = false

                val prompt = BiometricPrompt(
                    activity,
                    getExecutor(activity),
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            synchronized(latch) {
                                resultHolder["success"] = true
                                resultHolder["authenticated"] = true
                                resultHolder["message"] = "Authentication successful."
                                finished = true
                                latch.notify()
                            }
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            synchronized(latch) {
                                resultHolder["success"] = false
                                resultHolder["authenticated"] = false
                                resultHolder["code"] = errorCode
                                resultHolder["message"] = errString.toString()
                                finished = true
                                latch.notify()
                            }
                        }

                        override fun onAuthenticationFailed() {
                            synchronized(latch) {
                                resultHolder["success"] = false
                                resultHolder["authenticated"] = false
                                resultHolder["message"] = "Biometric not recognized."
                            }
                        }
                    }
                )

                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle(title)
                    .setSubtitle(subtitle)
                    .setDescription(reason)
                    .setNegativeButtonText(negativeButton)
                    .build()

                activity.runOnUiThread {
                    prompt.authenticate(promptInfo)
                }

                synchronized(latch) {
                    while (!finished) {
                        latch.wait()
                    }
                }

                BridgeResponse.success(resultHolder)
            } catch (e: Exception) {
                BridgeResponse.error(
                    makeError("BIOMETRIC_AUTH_ERROR", e.message ?: "Authentication failed.")
                )
            }
        }
    }
}