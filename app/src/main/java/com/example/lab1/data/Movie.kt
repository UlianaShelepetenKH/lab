package com.example.lab1.data

data class Movie(
    val id: Int,
    val title: String,
    val year: Int,
    val genre: String,
    val rating: Double
)

val mockMovies = listOf(
    Movie(1, "Inception", 2010, "Фантастика", 8.8),
    Movie(2, "Interstellar", 2014, "Фантастика", 8.7),
    Movie(3, "The Dark Knight", 2008, "Бойовик", 9.0),
    Movie(4, "Avatar", 2009, "Фантастика", 7.9),
    Movie(5, "Titanic", 1997, "Мелодрама", 7.9),
    Movie(6, "The Matrix", 1999, "Фантастика", 8.7),
    Movie(7, "Gladiator", 2000, "Бойовик", 8.5),
    Movie(8, "Joker", 2019, "Драма", 8.3)
)