package com.example.gopetalk_clean.network

import com.example.gopetalk_clean.data.api.AuthInterceptor
import com.example.gopetalk_clean.data.storage.SessionManager
import io.mockk.every
import io.mockk.mockk
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class `AuthInterceptorTest.kt` {

    private lateinit var server: MockWebServer

    @Before fun setup() { server = MockWebServer(); server.start() }
    @After fun teardown() { server.shutdown() }

    @Test
    fun `agrega Authorization Bearer cuando hay token`() {
        val fakeSession = mockk<SessionManager>()
        every { fakeSession.getAccessToken() } returns "ABC123"

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(fakeSession))
            .build()

        server.enqueue(MockResponse().setResponseCode(200).setBody("{}"))

        val req = Request.Builder().url(server.url("/test")).build()
        client.newCall(req).execute().use { /* ignore body */ }

        val recorded = server.takeRequest()
        assertEquals("Bearer ABC123", recorded.getHeader("Authorization"))
    }

    @Test
    fun `no agrega Authorization cuando token es null o vacio`() {
        val fakeSession = mockk<SessionManager>()
        every { fakeSession.getAccessToken() } returns null

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(fakeSession))
            .build()

        server.enqueue(MockResponse().setResponseCode(200).setBody("{}"))

        val req = Request.Builder().url(server.url("/test")).build()
        client.newCall(req).execute().use { }

        val recorded = server.takeRequest()
        assertEquals(null, recorded.getHeader("Authorization"))
    }
}
