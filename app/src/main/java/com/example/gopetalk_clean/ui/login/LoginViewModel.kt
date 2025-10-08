package com.example.gopetalk_clean.ui.login

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gopetalk_clean.data.api.LoginRequest
import com.example.gopetalk_clean.data.storage.SessionManager
import com.example.gopetalk_clean.domain.state.LoginUiState
import com.example.gopetalk_clean.domain.usecase.LoginUseCase
import com.example.gopetalk_clean.event.LoginUiEvent
import com.example.gopetalk_clean.utils.AppError
import com.example.gopetalk_clean.utils.toAppError
import com.example.gopetalk_clean.utils.toAppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Response
import javax.inject.Inject
import com.example.gopetalk_clean.utils.AppError
import com.example.gopetalk_clean.utils.AppResult
import com.example.gopetalk_clean.utils.toAppResult
import com.example.gopetalk_clean.utils.toAppError


@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val loginState: StateFlow<LoginUiState> = _loginState

    private val _uiEvent = MutableSharedFlow<LoginUiEvent>()
    val uiEvent: SharedFlow<LoginUiEvent> = _uiEvent

    fun login(email: String, password: String) {
        if (!isValidEmail(email)) {
            emitEvent(LoginUiEvent.ShowEmailError("Email inválido"))
            return
        }
        if (password.isBlank()) {
            emitEvent(LoginUiEvent.ShowPasswordError("La contraseña es obligatoria"))
            return
        }

        viewModelScope.launch {
            _loginState.value = LoginUiState.Loading
            try {
                val response: Response<com.example.gopetalk_clean.data.api.LoginResponse> =
                    loginUseCase(LoginRequest(email, password))

                when (val result = response.toAppResult()) {
                    is com.example.gopetalk_clean.utils.AppResult.Success -> {
                        val body = result.data
                        // Persistir sesión
                        sessionManager.saveAccessToken(body.token)
                        sessionManager.saveUserId(body.user_id.toString())

                        _loginState.value = LoginUiState.Success(body)
                        emitEvent(LoginUiEvent.ShowMessage("Bienvenido ${body.first_name}"))
                        emitEvent(LoginUiEvent.NavigateToMain)
                    }
                    is com.example.gopetalk_clean.utils.AppResult.Error -> {
                        val msg = when (val err = result.cause) {
                            AppError.Unauthorized -> "Usuario o contraseña incorrectos"
                            is AppError.Server -> "Error del servidor (${err.code})"
                            AppError.Network -> "Sin conexión"
                            is AppError.Unknown -> err.t.message ?: "Error desconocido"
                        }
                        _loginState.value = LoginUiState.Error(msg)
                        emitEvent(LoginUiEvent.ShowMessage(msg))
                    }
                }
            } catch (t: Throwable) {
                val e = t.toAppError()
                val msg = when (e) {
                    AppError.Network -> "Sin conexión"
                    is AppError.Unknown -> e.t.message ?: "Error desconocido"
                    is AppError.Server -> "Error del servidor (${e.code})"
                    AppError.Unauthorized -> "Usuario o contraseña incorrectos"
                }
                _loginState.value = LoginUiState.Error(msg)
                emitEvent(LoginUiEvent.ShowMessage(msg))
            }
        }
    }

    fun goToRegister() {
        emitEvent(LoginUiEvent.NavigateToRegister)
    }

    private fun emitEvent(event: LoginUiEvent) {
        viewModelScope.launch { _uiEvent.emit(event) }
    }

    private fun isValidEmail(email: String): Boolean =
        email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
}
