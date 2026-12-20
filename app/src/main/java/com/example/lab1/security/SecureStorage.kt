
package com.example.lab1.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object SecureStorage {

    fun getEncryptedPrefs(context: Context): SharedPreferences {

        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            "secret_user_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun saveToken(context: Context, token: String) {
        getEncryptedPrefs(context)
            .edit()
            .putString("session_token", token)
            .apply()
    }

    fun getToken(context: Context): String? {
        return getEncryptedPrefs(context)
            .getString("session_token", null)
    }

    fun clearToken(context: Context) {
        getEncryptedPrefs(context)
            .edit()
            .remove("session_token")
            .apply()
    }
}