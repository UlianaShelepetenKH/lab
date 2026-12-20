
package com.example.lab1.repository

import com.example.lab1.data.ItemDao
import com.example.lab1.data.ItemEntity
import com.example.lab1.network.ApiService
import com.example.lab1.network.toEntity
import kotlinx.coroutines.flow.Flow

class ItemRepository(
    private val api: ApiService,
    private val dao: ItemDao
) {

    // Room залишається єдиним джерелом даних для UI
    val itemsFlow: Flow<List<ItemEntity>> =
        dao.getAllItems()

    // Завантаження першої сторінки
    suspend fun syncItems() {
        val response = api.getCharacters(page = 1)

        val entities = response.results.map {
            it.toEntity()
        }

        dao.insertAll(entities)
    }

    // Завантаження наступної сторінки
    // Повертає true, якщо існує ще одна сторінка
    suspend fun syncNextPage(page: Int): Boolean {

        val response = api.getCharacters(page = page)

        val entities = response.results.map {
            it.toEntity()
        }

        dao.insertAll(entities)

        return response.info.next != null
    }
}
