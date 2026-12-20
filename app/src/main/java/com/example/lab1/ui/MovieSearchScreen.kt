package com.example.lab1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.lab1.data.Movie
import com.example.lab1.data.mockMovies

@Composable
fun MovieSearchScreen() {

    var searchText by remember { mutableStateOf("") }

    var searchResults by remember {
        mutableStateOf(emptyList<Movie>())
    }

    var searchPerformed by remember {
        mutableStateOf(false)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "🎬 Movie Tracker",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Введіть назву фільму") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    searchResults = mockMovies.filter {
                        it.title.contains(
                            searchText.trim(),
                            ignoreCase = true
                        )
                    }
                    searchPerformed = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Знайти фільм")
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (searchPerformed) {
                if (searchResults.isNotEmpty()) {

                    LazyColumn {
                        items(searchResults) { movie ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = movie.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text("Рік: ${movie.year}")
                                    Text("Жанр: ${movie.genre}")
                                    Text("Рейтинг: ${movie.rating}/10")
                                }
                            }
                        }
                    }

                } else {
                    Text("Фільмів не знайдено")
                }
            }
        }
    }
}
