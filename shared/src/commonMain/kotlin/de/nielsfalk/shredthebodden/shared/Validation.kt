package de.nielsfalk.shredthebodden.shared

/**
 * Validation helpers shared between client and server.
 */
fun requireNotBlank(value: String, field: String): String {
    require(value.isNotBlank()) { "$field must not be blank" }
    return value
}
