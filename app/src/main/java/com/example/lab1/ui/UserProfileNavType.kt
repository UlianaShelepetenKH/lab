package com.example.lab1.ui

import android.net.Uri
import android.os.Bundle
import androidx.navigation.NavType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object UserProfileNavType : NavType<UserProfile>(
    isNullableAllowed = false
) {
    override fun get(
        bundle: Bundle,
        key: String
    ): UserProfile? {
        return bundle.getString(key)?.let {
            Json.decodeFromString<UserProfile>(it)
        }
    }

    override fun parseValue(value: String): UserProfile {
        return Json.decodeFromString(
            Uri.decode(value)
        )
    }

    override fun serializeAsValue(value: UserProfile): String {
        return Uri.encode(
            Json.encodeToString(value)
        )
    }

    override fun put(
        bundle: Bundle,
        key: String,
        value: UserProfile
    ) {
        bundle.putString(
            key,
            Json.encodeToString(value)
        )
    }
}