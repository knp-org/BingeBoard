package org.knp.bingeboard.data.repository

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.knp.bingeboard.data.api.TvdbApiService
import org.knp.bingeboard.data.model.TvdbLoginRequest
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class TvdbSessionManager @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    // Using Provider to break circular dependency (Manager -> ApiService -> Interceptor -> Manager)
    private val tvdbApiServiceProvider: Provider<TvdbApiService> 
) {
    private var currentToken: String? = null
    // The API key the current token was issued for. A token is only reused
    // while the saved key still matches, so changing or clearing the key in
    // Settings ends the old session immediately.
    private var tokenApiKey: String? = null
    private val mutex = Mutex()

    /**
     * Returns a valid JWT token, fetching a new one if necessary.
     */
    suspend fun getValidToken(): String? {
        return mutex.withLock {
            val apiKey = userPreferencesRepository.tvdbApiKey.first()
            if (apiKey.isBlank()) {
                currentToken = null
                tokenApiKey = null
                return@withLock null
            }
            val token = currentToken
            if (token != null && tokenApiKey == apiKey) {
                return@withLock token
            }
            fetchNewToken(apiKey)
        }
    }

    /**
     * Drops [rejectedToken] if it is still the current one, so concurrent
     * requests that all got a 401 trigger only one fresh login.
     */
    suspend fun invalidate(rejectedToken: String) {
        mutex.withLock {
            if (currentToken == rejectedToken) {
                currentToken = null
                tokenApiKey = null
            }
        }
    }

    private suspend fun fetchNewToken(apiKey: String): String? {
        currentToken = null
        tokenApiKey = null
        return try {
            val response = tvdbApiServiceProvider.get().login(TvdbLoginRequest(apikey = apiKey))
            response.data?.token?.also { token ->
                currentToken = token
                tokenApiKey = apiKey
            }
        } catch (e: Exception) {
            null
        }
    }
}
