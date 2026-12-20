
package com.example.lab1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.lab1.viewmodel.LoginViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LoginScreen(
    onNavigateToHome: (String) -> Unit
) {
    val context = LocalContext.current

    val loginViewModel: LoginViewModel = viewModel(
        factory = LoginViewModel.Factory
    )

    val users by loginViewModel.recentUsers
        .collectAsStateWithLifecycle()

    var username by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Авторизація",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Введіть ім'я користувача") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                val name = username.trim()

                if (name.isNotEmpty()) {
                    loginViewModel.saveLogin(name) {
                        onNavigateToHome(name)
                    }
                }
            },
            enabled = username.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Увійти")
        }

        HorizontalDivider()

        Text(
            text = "Останні входи",
            style = MaterialTheme.typography.titleLarge
        )

        if (users.isEmpty()) {
            Text(
                text = "Історія входів поки порожня.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            users.forEach { user ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = user.username,
                            style = MaterialTheme.typography.titleMedium
                        )

                        val date = SimpleDateFormat(
                            "dd.MM.yyyy HH:mm:ss",
                            Locale.getDefault()
                        ).format(Date(user.loginTime))

                        Text(
                            text = "Час входу: $date",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}