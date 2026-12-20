
package com.example.lab1.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab1.data.AppDatabase
import com.example.lab1.data.UserEntity
import com.example.lab1.security.SecureStorage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class LoginViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val userDao = AppDatabase
        .getDatabase(application)
        .userDao()

    val recentUsers: StateFlow<List<UserEntity>> =
        userDao.getRecentUsers().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveLogin(username: String, onSaved: () -> Unit) {

        viewModelScope.launch {

            // Зберігаємо користувача в Room
            userDao.insertUser(
                UserEntity(username = username)
            )

            // Створюємо демонстраційний токен
            val token = UUID.randomUUID().toString()

            // Зберігаємо токен у зашифрованому сховищі
            SecureStorage.saveToken(
                getApplication(),
                token
            )

            // Переходимо на наступний екран
            onSaved()
        }
    }

    companion object {

        val Factory: ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: androidx.lifecycle.viewmodel.CreationExtras
                ): T {
                    val application =
                        extras[androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                            ?: throw IllegalStateException("Application not found")

                    return LoginViewModel(application) as T
                }
            }
    }
}