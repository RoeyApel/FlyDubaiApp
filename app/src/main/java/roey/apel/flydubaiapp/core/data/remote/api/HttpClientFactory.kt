package roey.apel.flydubaiapp.core.data.remote.api

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.ANDROID
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.bearerAuth
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage

object HttpClientFactory {
    fun create(engine: HttpClientEngine, sessionStorage: SessionStorage): HttpClient = HttpClient(engine) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(bearerTokenPlugin(sessionStorage))
        install(Logging) {
            logger = Logger.ANDROID
            // INFO only: bodies contain card details and headers contain the JWT.
            level = LogLevel.INFO
        }
        defaultRequest {
            contentType(ContentType.Application.Json)
        }
    }

    /**
     * Adds the stored JWT to every request, and logs out when the backend rejects it with a 401.
     * Ktor's Auth plugin is not used because it caches the first token it loads (none, before
     * login) and only sends it after a 401 with a WWW-Authenticate header, which the backend
     * doesn't send. The backend has no refresh token.
     */
    private fun bearerTokenPlugin(sessionStorage: SessionStorage) = createClientPlugin("BearerToken") {
        onRequest { request, _ ->
            sessionStorage.getAccessToken()?.let { request.bearerAuth(it) }
        }
        onResponse { response ->
            if (response.status != HttpStatusCode.Unauthorized) return@onResponse
            val rejectedToken = response.call.request.headers[HttpHeaders.Authorization]
                ?.removePrefix("Bearer ")
                ?: return@onResponse // e.g. a wrong password on /auth/login: no session to end.
            // Only clear it if it's still the stored token, so a late 401 can't undo a newer login.
            if (rejectedToken == sessionStorage.getAccessToken()) {
                sessionStorage.setAccessToken(null)
            }
        }
    }
}
