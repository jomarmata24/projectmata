package com.projectmata.mobilesecurestorage

import android.content.Context
import androidx.fragment.app.FragmentActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.nativephp.mobile.bridge.BridgeError
import com.nativephp.mobile.bridge.BridgeFunction
import com.nativephp.mobile.bridge.BridgeResponse

object SecureStoragePlugin {

    private const val PREFS_NAME = "projectmata_secure_storage"

    private fun makeError(code: String, message: String): BridgeError {
        val ctor = BridgeError::class.java.getDeclaredConstructor(
            String::class.java,
            String::class.java
        )
        ctor.isAccessible = true
        return ctor.newInstance(code, message)
    }

    private fun securePrefs(activity: FragmentActivity) =
        EncryptedSharedPreferences.create(
            activity,
            PREFS_NAME,
            MasterKey.Builder(activity)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build(),
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

    class SetItem(private val activity: FragmentActivity) : BridgeFunction {
        override fun execute(parameters: Map<String, Any>): Map<String, Any> {
            return try {
                val key = parameters["key"]?.toString()?.trim().orEmpty()
                val value = parameters["value"]?.toString() ?: ""

                if (key.isEmpty()) {
                    return BridgeResponse.error(
                        makeError("INVALID_KEY", "The key is required.")
                    )
                }

                val prefs = securePrefs(activity)
                prefs.edit().putString(key, value).apply()

                BridgeResponse.success(
                    mapOf(
                        "success" to true,
                        "message" to "Value stored successfully.",
                        "key" to key
                    )
                )
            } catch (e: Exception) {
                BridgeResponse.error(
                    makeError("SET_ITEM_ERROR", e.message ?: "Failed to store value.")
                )
            }
        }
    }

    class GetItem(private val activity: FragmentActivity) : BridgeFunction {
    override fun execute(parameters: Map<String, Any>): Map<String, Any> {
        return try {
            val key = parameters["key"]?.toString()?.trim().orEmpty()

            if (key.isEmpty()) {
                return BridgeResponse.error(
                    makeError("INVALID_KEY", "The key is required.")
                )
            }

            val prefs = securePrefs(activity)
            val value = prefs.getString(key, null)

            BridgeResponse.success(
                mapOf<String, Any>(
                    "success" to true,
                    "key" to key,
                    "value" to (value ?: ""),
                    "found" to (value != null)
                )
            )
        } catch (e: Exception) {
            BridgeResponse.error(
                makeError("GET_ITEM_ERROR", e.message ?: "Failed to read value.")
            )
        }
    }
}

    class RemoveItem(private val activity: FragmentActivity) : BridgeFunction {
        override fun execute(parameters: Map<String, Any>): Map<String, Any> {
            return try {
                val key = parameters["key"]?.toString()?.trim().orEmpty()

                if (key.isEmpty()) {
                    return BridgeResponse.error(
                        makeError("INVALID_KEY", "The key is required.")
                    )
                }

                val prefs = securePrefs(activity)
                prefs.edit().remove(key).apply()

                BridgeResponse.success(
                    mapOf(
                        "success" to true,
                        "message" to "Value removed successfully.",
                        "key" to key
                    )
                )
            } catch (e: Exception) {
                BridgeResponse.error(
                    makeError("REMOVE_ITEM_ERROR", e.message ?: "Failed to remove value.")
                )
            }
        }
    }

    class Clear(private val activity: FragmentActivity) : BridgeFunction {
        override fun execute(parameters: Map<String, Any>): Map<String, Any> {
            return try {
                val prefs = securePrefs(activity)
                prefs.edit().clear().apply()

                BridgeResponse.success(
                    mapOf(
                        "success" to true,
                        "message" to "Secure storage cleared successfully."
                    )
                )
            } catch (e: Exception) {
                BridgeResponse.error(
                    makeError("CLEAR_ERROR", e.message ?: "Failed to clear secure storage.")
                )
            }
        }
    }
}