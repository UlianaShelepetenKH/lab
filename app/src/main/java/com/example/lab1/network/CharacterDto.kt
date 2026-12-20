package com.example.lab1.network

import com.example.lab1.data.ItemEntity

data class CharacterResponseDto(
    val info: PageInfoDto,
    val results: List<CharacterDto>
)

data class PageInfoDto(
    val count: Int,
    val pages: Int,
    val next: String?,
    val prev: String?
)

data class CharacterDto(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val image: String
)

// Mapper: перетворення DTO у Room Entity
fun CharacterDto.toEntity(): ItemEntity {
    return ItemEntity(
        id = id,
        name = name,
        status = status,
        species = species,
        imageUrl = image
    )

}

