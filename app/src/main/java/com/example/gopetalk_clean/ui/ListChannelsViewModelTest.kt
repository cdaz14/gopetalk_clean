package com.example.gopetalk_clean.ui

import app.cash.turbine.test
import com.example.gopetalk_clean.domain.repository.ChannelRepository
import com.example.gopetalk_clean.domain.usecase.GetChannelUsersUseCase
import com.example.gopetalk_clean.domain.usecase.GetChannelsUseCase
import com.example.gopetalk_clean.ui.channels.ListChannelsViewModel
import com.example.gopetalk_clean.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals

private class FakeChannelRepository(
    private val channels: List<String> = listOf("general", "random"),
    private val throwOnGet: Boolean = false
) : ChannelRepository {
    override suspend fun getChannels(): List<String> {
        if (throwOnGet) throw RuntimeException("boom")
        return channels
    }
    override suspend fun getChannelUsers(canal: String): List<String> = listOf("alice","bob")
    override suspend fun disconnectFromChannel() {}
}

@OptIn(ExperimentalCoroutinesApi::class)
class ListChannelsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun `loadChannels exito actualiza estado con lista`() = runTest {
        val repo = FakeChannelRepository()
        val vm = ListChannelsViewModel(
            GetChannelsUseCase(repo),
            GetChannelUsersUseCase(repo)
        )

        vm.channelState.test {
            vm.loadChannels()
            val first = awaitItem() // estado inicial
            val second = awaitItem() // Loading
            val third = awaitItem() // Result
            assertEquals(true, second.isLoading)
            assertEquals(false, third.isLoading)
            assertEquals(listOf("general","random"), third.channels)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadChannels error deja lista vacia y errorMessage`() = runTest {
        val repo = FakeChannelRepository(throwOnGet = true)
        val vm = ListChannelsViewModel(
            GetChannelsUseCase(repo),
            GetChannelUsersUseCase(repo)
        )

        vm.channelState.test {
            vm.loadChannels()
            awaitItem() // initial
            awaitItem() // loading
            val errorState = awaitItem()
            assertEquals(false, errorState.isLoading)
            assertEquals(0, errorState.channels.size)
            assert(errorState.errorMessage?.isNotBlank() == true)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
