package com.example.gopetalk_clean.ui.info

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gopetalk_clean.domain.state.InfoChannelUiState
import com.example.gopetalk_clean.domain.usecase.ConnectToChannelUseCase
import com.example.gopetalk_clean.domain.usecase.DisconnectFromChannelUseCase
import com.example.gopetalk_clean.domain.usecase.GetChannelsUseCase
import com.example.gopetalk_clean.domain.usecase.GetChannelUsersUseCase
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@AndroidEntryPoint
class InfoChannelsViewModel @Inject constructor(
    private val getChannelsUseCase: GetChannelsUseCase,
    private val getChannelUsersUseCase: GetChannelUsersUseCase,
    private val connectToChannelUseCase: ConnectToChannelUseCase,
    private val disconnectFromChannelUseCase: DisconnectFromChannelUseCase
) : ViewModel() {

    class InfoChannelFragment : Fragment() {

        private val viewModel: InfoChannelsViewModel by viewModels()

        // ...
        binding.btnDisconnect.setOnClickListener {
            viewModel.disconnectFromChannel()
        }
    }

    private val _uiState = MutableStateFlow(InfoChannelUiState())
    val uiState: StateFlow<InfoChannelUiState> = _uiState

    private var pollingJob: Job? = null

    fun fetchChannels() {
        viewModelScope.launch {
            try {
                val channels = getChannelsUseCase()
                _uiState.update { it.copy(channels = channels) }
            } catch (_: Throwable) {
                // opcional: manejar error
            }
        }
    }

    fun connectToChannel(channelName: String, userId: String, token: String) {
        viewModelScope.launch {
            connectToChannelUseCase(channelName, userId, token)
            _uiState.update { it.copy(channelName = channelName, isConnected = true) }
            startUserPolling(channelName)
        }
    }

    private fun startUserPolling(channelName: String) {
        stopUserPolling()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                try {
                    val users = getChannelUsersUseCase(channelName)
                    _uiState.update { it.copy(userCountText = users.size.toString()) }
                } catch (_: Throwable) {
                    // opcional: manejar error
                }
                delay(3000)
            }
        }
    }

    fun stopUserPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    fun disconnectFromChannel() {
        viewModelScope.launch {
            disconnectFromChannelUseCase()
            stopUserPolling()
            _uiState.update {
                it.copy(
                    channelName = null,
                    isConnected = false,
                    userCountText = "N/A"
                )
            }
        }
    }
}
