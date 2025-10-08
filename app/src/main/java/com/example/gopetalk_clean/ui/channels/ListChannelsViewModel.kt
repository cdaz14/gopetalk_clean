package com.example.gopetalk_clean.ui.channels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gopetalk_clean.domain.state.ChannelUiState
import com.example.gopetalk_clean.domain.usecase.GetChannelsUseCase
import com.example.gopetalk_clean.domain.usecase.GetChannelUsersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ListChannelsViewModel @Inject constructor(
    private val getChannelsUseCase: GetChannelsUseCase,
    private val getChannelUsersUseCase: GetChannelUsersUseCase
) : ViewModel() {

    private val _channelState = MutableStateFlow(ChannelUiState())
    val channelState: StateFlow<ChannelUiState> = _channelState

    private val _channelUsers = MutableLiveData<List<String>>(emptyList())
    val channelUsers: LiveData<List<String>> = _channelUsers

    private val _currentChannel = MutableLiveData<String>()
    val currentChannel: LiveData<String> = _currentChannel

    fun loadChannels() {
        viewModelScope.launch {
            _channelState.value = _channelState.value.copy(isLoading = true, errorMessage = null)
            try {
                val channels = getChannelsUseCase()
                _channelState.value = ChannelUiState(isLoading = false, channels = channels, errorMessage = null)
            } catch (t: Throwable) {
                _channelState.value = ChannelUiState(isLoading = false, channels = emptyList(), errorMessage = t.message ?: "Error cargando canales")
            }
        }
    }

    fun loadChannelUsers(canal: String) {
        viewModelScope.launch {
            try {
                _channelUsers.value = getChannelUsersUseCase(canal)
            } catch (_: Throwable) {
                _channelUsers.value = emptyList()
            }
        }
    }

    fun changeChannel(canal: String) {
        _currentChannel.value = canal
        loadChannelUsers(canal)
    }
}
