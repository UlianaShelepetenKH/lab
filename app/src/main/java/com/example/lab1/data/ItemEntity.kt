
package com.example.lab1.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey
    val id: Int,

    val name: String,

    val status: String,

    val species: String,

    val imageUrl: String
)
