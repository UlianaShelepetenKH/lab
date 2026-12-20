
package com.example.lab1.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.example.lab1.data.ItemEntity
import com.example.lab1.viewmodel.ItemsViewModel
import com.example.lab1.viewmodel.ItemsUiState
import android.app.Application
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.collect
import androidx.compose.runtime.snapshotFlow

@Composable
fun ItemsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val itemsViewModel: ItemsViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory
            .getInstance(context.applicationContext as Application)
    )

    val state by itemsViewModel.uiState.collectAsStateWithLifecycle()

    val isLoadingMore by itemsViewModel.isLoadingMore
        .collectAsStateWithLifecycle()

    val hasMorePages by itemsViewModel.hasMorePages
        .collectAsStateWithLifecycle()

    val paginationError by itemsViewModel.paginationError
        .collectAsStateWithLifecycle()

    val listState = rememberLazyListState()

    // Автоматичне завантаження при наближенні до кінця списку
    if (state is ItemsUiState.Success) {

        val currentItems = (state as ItemsUiState.Success).items

        LaunchedEffect(listState, currentItems.size) {

            snapshotFlow {
                listState.layoutInfo.visibleItemsInfo
                    .lastOrNull()?.index
            }
                .filterNotNull()
                .distinctUntilChanged()
                .collect { lastVisibleIndex ->

                    if (lastVisibleIndex >= currentItems.size - 3) {
                        itemsViewModel.loadNextPage()
                    }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = "Персонажі",
                style = MaterialTheme.typography.headlineMedium
            )

            TextButton(onClick = onBack) {
                Text("Назад")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (val currentState = state) {

            is ItemsUiState.Loading -> {

                Column {
                    Text("Завантаження персонажів...")

                    repeat(5) {
                        ShimmerItem()
                    }
                }
            }

            is ItemsUiState.Success -> {

                Text(
                    text = "Збережено персонажів: ${currentState.items.size}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        itemsViewModel.refreshItems()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Оновити дані")
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = currentState.items,
                        key = { it.id }
                    ) { item ->
                        CharacterCard(item)
                    }

                    // Індикатор завантаження
                    if (isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    // Повторна спроба після помилки
                    if (paginationError != null) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Text(
                                    text = paginationError!!,
                                    color = MaterialTheme.colorScheme.error
                                )

                                Button(
                                    onClick = {
                                        itemsViewModel.loadNextPage()
                                    }
                                ) {
                                    Text("Повторити")
                                }
                            }
                        }
                    }

                    // Повідомлення про завершення списку
                    if (!hasMorePages && !isLoadingMore) {
                        item {
                            Text(
                                text = "Усі персонажі завантажені",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            is ItemsUiState.Error -> {

                Text(
                    text = currentState.message,
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        itemsViewModel.refreshItems()
                    }
                ) {
                    Text("Повторити")
                }
            }
        }
    }
}

@Composable
fun CharacterCard(item: ItemEntity) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                modifier = Modifier.size(110.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Text("Вид: ${item.species}")

                Text("Статус: ${item.status}")
            }
        }
    }
}

@Composable
fun ShimmerItem() {

    val transition = rememberInfiniteTransition(
        label = "shimmer"
    )

    val alpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmerAlpha"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(110.dp)
                    .alpha(alpha)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(12.dp)
                    )
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(18.dp)
                        .alpha(alpha)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(8.dp)
                        )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(14.dp)
                        .alpha(alpha)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(8.dp)
                        )
                )
            }
        }
    }
}
