
package com.example.lab1.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab1.data.AppDatabase
import com.example.lab1.data.ItemEntity
import com.example.lab1.network.RetrofitClient
import com.example.lab1.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Стани відображення списку персонажів
sealed interface ItemsUiState {

    data object Loading : ItemsUiState

    data class Success(
        val items: List<ItemEntity>
    ) : ItemsUiState

    data class Error(
        val message: String
    ) : ItemsUiState
}

class ItemsViewModel(
    application: Application,
    private val repository: ItemRepository
) : AndroidViewModel(application) {

    // Конструктор для звичайної роботи застосунку
    constructor(application: Application) : this(
        application,
        ItemRepository(
            api = RetrofitClient.api,
            dao = AppDatabase.getDatabase(application).itemDao()
        )
    )

    // Помилка початкового завантаження
    private val syncError = MutableStateFlow<String?>(null)

    // Номер наступної сторінки
    private var nextPage = 2

    // Чи існують наступні сторінки
    private var hasMore = true

    // Стан завантаження наступної сторінки
    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> =
        _isLoadingMore.asStateFlow()

    // Стан наявності наступних сторінок
    private val _hasMorePages = MutableStateFlow(true)
    val hasMorePages: StateFlow<Boolean> =
        _hasMorePages.asStateFlow()

    // Помилка пагінації
    private val _paginationError = MutableStateFlow<String?>(null)
    val paginationError: StateFlow<String?> =
        _paginationError.asStateFlow()

    // Основний стан інтерфейсу
    val uiState: StateFlow<ItemsUiState> =
        combine(
            repository.itemsFlow,
            syncError
        ) { items, error ->

            when {
                items.isNotEmpty() -> {
                    ItemsUiState.Success(items)
                }

                error != null -> {
                    ItemsUiState.Error(error)
                }

                else -> {
                    ItemsUiState.Loading
                }
            }

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ItemsUiState.Loading
        )

    init {
        refreshItems()
    }

    // Завантаження першої сторінки
    fun refreshItems() {

        if (_isLoadingMore.value) return

        viewModelScope.launch {

            syncError.value = null
            _paginationError.value = null

            nextPage = 2
            hasMore = true
            _hasMorePages.value = true

            try {
                repository.syncItems()

            } catch (e: Exception) {

                syncError.value =
                    "Не вдалося завантажити дані. Перевірте інтернет-з'єднання."
            }
        }
    }

    // Завантаження наступної сторінки
    fun loadNextPage() {

        if (_isLoadingMore.value || !hasMore) {
            return
        }

        viewModelScope.launch {

            _isLoadingMore.value = true
            _paginationError.value = null

            try {

                val hasNext =
                    repository.syncNextPage(nextPage)

                nextPage++

                hasMore = hasNext
                _hasMorePages.value = hasNext

            } catch (e: Exception) {

                _paginationError.value =
                    "Не вдалося завантажити наступну сторінку."

            } finally {

                _isLoadingMore.value = false
            }
        }
    }
}
