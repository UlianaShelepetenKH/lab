
package com.example.lab1.viewmodel

import android.app.Application
import com.example.lab1.repository.ItemRepository
import com.example.lab1.data.ItemEntity
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import io.mockk.coVerify

@OptIn(ExperimentalCoroutinesApi::class)
class ItemsViewModelTest {

    private val testDispatcher: TestDispatcher =
        StandardTestDispatcher()

    private lateinit var repository: ItemRepository
    private lateinit var application: Application

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        repository = mockk()
        application = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading`() = runTest(testDispatcher) {

        every {
            repository.itemsFlow
        } returns flowOf(emptyList())

        coEvery {
            repository.syncItems()
        } returns Unit

        val viewModel = ItemsViewModel(application, repository)

        assertEquals(
            ItemsUiState.Loading,
            viewModel.uiState.value
        )
    }

    @Test
    fun `successful loading returns Success state`() =
        runTest(testDispatcher) {

            val item = mockk<ItemEntity>()

            every {
                repository.itemsFlow
            } returns flowOf(listOf(item))

            coEvery {
                repository.syncItems()
            } returns Unit

            val viewModel = ItemsViewModel(application, repository)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                viewModel.uiState.collect()
            }

            advanceUntilIdle()

            assertEquals(
                ItemsUiState.Success(listOf(item)),
                viewModel.uiState.value
            )
        }

    @Test
    fun `network error returns Error state`() =
        runTest(testDispatcher) {

            every {
                repository.itemsFlow
            } returns flowOf(emptyList())

            coEvery {
                repository.syncItems()
            } throws RuntimeException("Network error")

            val viewModel = ItemsViewModel(application, repository)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                viewModel.uiState.collect()
            }

            advanceUntilIdle()

            assertEquals(
                ItemsUiState.Error(
                    "Не вдалося завантажити дані. Перевірте інтернет-з'єднання."
                ),
                viewModel.uiState.value
            )
        }
    @Test
    fun `loading next page updates hasMorePages`() =
        runTest(testDispatcher) {

            every {
                repository.itemsFlow
            } returns flowOf(emptyList())

            coEvery {
                repository.syncItems()
            } returns Unit

            coEvery {
                repository.syncNextPage(2)
            } returns false

            val viewModel = ItemsViewModel(application, repository)

            advanceUntilIdle()

            viewModel.loadNextPage()

            advanceUntilIdle()

            coVerify(exactly = 1) {
                repository.syncNextPage(2)
            }

            assertEquals(
                false,
                viewModel.hasMorePages.value
            )
        }
}
