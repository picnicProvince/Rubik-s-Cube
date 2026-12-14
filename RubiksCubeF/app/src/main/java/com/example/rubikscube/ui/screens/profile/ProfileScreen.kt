
package com.example.rubikscube.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ProfileScreen(
    vm: ProfileViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Профиль",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
        )

        if (state.isRestoringSession) {
            CircularProgressIndicator()
            Text("Восстанавливаю сеанс...")
            return@Column
        }

        if (state.isSignedIn) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Вы вошли!",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text("Логин: ${state.username ?: "—"}")
                    //Text("Role: ${state.role ?: "—"}")

                    Text(
                        text = "Ваш сеанс сохранен на устройстве.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Button(
                        onClick = vm::logout,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Выйти из аккаунта")
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(
                    onClick = { vm.setRegistrationMode(false) }
                ) {
                    Text(
                        text = "Войти в аккаунт",
                        color = if (!state.isRegistrationMode)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }

                TextButton(
                    onClick = { vm.setRegistrationMode(true) }
                ) {
                    Text(
                        text = "Зарегестрироваться",
                        color = if (state.isRegistrationMode)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Text(
                text = if (state.isRegistrationMode)
                    "Создать аккаунт"
                else
                    "Добро пожаловать!",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = state.name,
                onValueChange = vm::onNameChange,
                label = { Text("Логин") },
                singleLine = true,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            if (state.isRegistrationMode) {
                OutlinedTextField(
                    value = state.email,
                    onValueChange = vm::onEmailChange,
                    label = { Text("Email") },
                    singleLine = true,
                    enabled = !state.isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = state.password,
                onValueChange = vm::onPasswordChange,
                label = { Text("Пароль") },
                singleLine = true,
                enabled = !state.isLoading,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (state.error != null) {
                Text(
                    text = state.error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = {
                    if (state.isRegistrationMode) {
                        vm.register()
                    } else {
                        vm.login()
                    }
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.padding(horizontal = 4.dp))
                    Text("Подождите...")
                } else {
                    Text(
                        if (state.isRegistrationMode)
                            "Создать аккаунт"
                        else
                            "Войти в аккаунт"
                    )
                }
            }

            if (!state.error.isNullOrBlank()) {
                TextButton(onClick = vm::retrySessionRestore) {
                    Text("Попробуйте войти заново")
                }
            }
        }
    }
}
