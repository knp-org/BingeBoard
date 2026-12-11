package org.knp.bingeboard.data.api

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import org.knp.bingeboard.data.repository.TvdbSessionManager
import org.knp.bingeboard.data.repository.UserPreferencesRepository
import javax.inject.Inject

class TvdbAuthInterceptor @Inject constructor(
    private val sessionManager: TvdbSessionManager,
    private val userPreferencesRepository: UserPreferencesRepository
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Don't add auth token to login request
        if (originalRequest.url.encodedPath.endsWith("/login")) {
            return chain.proceed(originalRequest)
        }

        // Get token and language synchronously (OkHttp interceptors are synchronous)
        val token = runBlocking { sessionManager.getValidToken() }
        val language = runBlocking { userPreferencesRepository.language.first() }

        if (token == null) {
            // No API key / login failed: proceed unauthenticated (TVDB will answer 401).
            return chain.proceed(
                originalRequest.newBuilder()
                    .header("Accept", "application/json")
                    .header("Accept-Language", language)
                    .build()
            )
        }

        val response = chain.proceed(originalRequest.withAuth(token, language))
        if (response.code != 401) return response

        // Token expired or revoked: log in again and retry once.
        response.close()
        runBlocking { sessionManager.invalidate(token) }
        val freshToken = runBlocking { sessionManager.getValidToken() }
            ?: return chain.proceed(originalRequest.withAuth(token, language))
        return chain.proceed(originalRequest.withAuth(freshToken, language))
    }

    private fun Request.withAuth(token: String, language: String): Request =
        newBuilder()
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/json")
            .header("Accept-Language", language)
            .build()
}
