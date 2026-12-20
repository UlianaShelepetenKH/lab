
package com.example.lab1.ui

import kotlinx.serialization.Serializable

@Serializable
object LoginRoute
@Serializable
object ItemsRoute
@Serializable
data class HomeRoute(
    val username: String
)

@Serializable
data class UserProfile(
    val name: String,
    val email: String,
    val age: Int
)

@Serializable
data class ProfileRoute(
    val profile: UserProfile
)
