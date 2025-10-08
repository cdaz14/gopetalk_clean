package com.example.gopetalk_clean.repository

import com.example.gopetalk_clean.data.api.AuthService
import com.example.gopetalk_clean.data.api.LoginRequest
import com.example.gopetalk_clean.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AuthRepositoryImplTest {

    private lateinit var server: MockWebServer
    private lateinit var service: AuthService

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
        service = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .client(OkHttpClient())
            .build()
            .create(AuthService::class.java)
    }

    @After
    fun teardown() {
        server.shutdown()
    }

    @Test
    fun `login exito devuelve cuerpo correcto`() = runBlocking {
        val json = """
          {
            "email":"test@demo.com",
            "first_name":"Test",
            "last_name":"User",
            "token":"TOKEN123",
            "user_id": 7
          }
        """.trimIndent()
        server.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val repo = AuthRepositoryImpl(service)
        val resp = repo.login(LoginRequest("test@demo.com","secret"))

        assertTrue(resp.isSuccessful)
        assertEquals("TOKEN123", resp.body()?.token)
        assertEquals(7, resp.body()?.user_id)
    }

    @Test
    fun `login 401 falla`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401).setBody("{}"))
        val repo = AuthRepositoryImpl(service)
        val resp = repo.login(LoginRequest("x@x.com","bad"))
        assertEquals(401, resp.code())
        assertEquals(false, resp.isSuccessful)
    }
}
