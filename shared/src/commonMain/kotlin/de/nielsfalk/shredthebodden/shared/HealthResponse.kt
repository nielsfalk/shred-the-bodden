package de.nielsfalk.shredthebodden.shared

import kotlinx.serialization.Serializable

/**
 * Response body of the health endpoint, shared between client and server.
 */
@Serializable
data class HealthResponse(val status: String, val service: String) {
    init {
        requireNotBlank(status, "status")
        requireNotBlank(service, "service")
    }
}
