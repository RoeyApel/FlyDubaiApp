package roey.apel.flydubaiapp.core.data.remote.api

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.ANDROID
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage

object HttpClientFactory {
    fun create(engine: HttpClientEngine, sessionStorage: SessionStorage): HttpClient = HttpClient(engine) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(Auth) {
            bearer {
                loadTokens {
                    sessionStorage.getAccessToken()?.let { BearerTokens(accessToken = it, refreshToken = null) }
                }
            }
        }
        install(Logging) {
            logger = Logger.ANDROID
            // INFO only: bodies contain card details and headers contain the JWT.
            level = LogLevel.INFO
        }
        defaultRequest {
            contentType(ContentType.Application.Json)
        }
    }
}
