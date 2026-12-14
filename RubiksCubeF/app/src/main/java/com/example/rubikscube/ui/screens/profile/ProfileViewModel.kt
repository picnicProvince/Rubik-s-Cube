package com.example.rubikscube.ui.screens.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rubikscube.auth.SessionExpiredException
import com.example.rubikscube.auth.SessionManager
import com.example.rubikscube.auth.SessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isRestoringSession: Boolean = true,
    val isSignedIn: Boolean = false,
    val isRegistrationMode: Boolean = true,
    val username: String? = null,
    val role: String? = null,
    val error: String? = null
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val session = SessionManager.get(application)

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            session.state.collect { s ->
                _state.value = when (s) {
                    SessionState.Loading -> _state.value.copy(
                        isRestoringSession = true,
                        isSignedIn = false,
                        username = null,
                        role = null
                    )
                    SessionState.SignedOut -> _state.value.copy(
                        isRestoringSession = false,
                        isSignedIn = false,
                        isRegistrationMode = false,   // expired -> show login, not register
                        username = null,
                        role = null
                    )
                    is SessionState.SignedIn -> _state.value.copy(
                        isRestoringSession = false,
                        isSignedIn = true,
                        username = s.username,
                        role = s.role
                    )
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _state.value = _state.value.copy(name = value, error = null)
    }

    fun onEmailChange(value: String) {
        _state.value = _state.value.copy(email = value, error = null)
    }

    fun onPasswordChange(value: String) {
        _state.value = _state.value.copy(password = value, error = null)
    }

    fun setRegistrationMode(value: Boolean) {
        _state.value = _state.value.copy(isRegistrationMode = value, error = null)
    }

    fun register() {
        val c = _state.value
        if (c.name.isBlank() || c.email.isBlank() || c.password.isBlank()) {
            showError("Заполните все поля."); return
        }
        if (!c.email.contains("@")) {
            showError("Введите корректный email."); return
        }
        if (c.password.length < 6) {
            showError("Пароль должен содержать минимум 6 символов."); return
        }
        runAuth { session.register(c.name, c.email, c.password) }
    }

    fun login() {
        val c = _state.value
        if (c.name.isBlank() || c.password.isBlank()) {
            showError("Введите логин и пароль."); return
        }
        runAuth { session.login(c.name, c.password) }
    }

    fun logout() {
        viewModelScope.launch {
            session.logout()
            _state.value = _state.value.copy(
                name = "",
                email = "",
                password = "",
                error = null,
                isRegistrationMode = false
            )
        }
    }

    fun retrySessionRestore() {
        viewModelScope.launch { session.retryRestore() }
    }

    private fun runAuth(block: suspend () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                block()
                _state.value = _state.value.copy(
                    isLoading = false,
                    password = "",
                    error = null
                )
            } catch (e: SessionExpiredException) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    isSignedIn = false,
                    isRegistrationMode = false,
                    error = "Сеанс закончен. Войдите заново."
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Аутентификация провалена."
                )
            }
        }
    }

    private fun showError(message: String) {
        _state.value = _state.value.copy(error = message)
    }
}