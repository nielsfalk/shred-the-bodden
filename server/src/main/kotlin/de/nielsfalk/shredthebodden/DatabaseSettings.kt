package de.nielsfalk.shredthebodden

import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder

/** How to reach the PostgreSQL database. */
class DatabaseSettings(
    val jdbcUrl: String,
    val user: String?,
    val password: String?,
) {
    companion object {
        /**
         * Reads `DATABASE_URL`, which may be a JDBC url (`jdbc:postgresql://…`) or
         * a PostgreSQL url (`postgres://user:password@host/database`). Credentials
         * missing from the url come from `DATABASE_USER` and `DATABASE_PASSWORD`.
         * Returns null when `DATABASE_URL` is not set or not a PostgreSQL url.
         */
        fun fromEnvironment(env: Map<String, String> = System.getenv()): DatabaseSettings? {
            val url = env["DATABASE_URL"]?.takeIf { it.isNotBlank() } ?: return null
            return parse(url, env["DATABASE_USER"], env["DATABASE_PASSWORD"])
        }

        fun parse(url: String, user: String?, password: String?): DatabaseSettings? {
            val trimmed = url.trim()
            val jdbc = trimmed.startsWith("jdbc:")
            val uri = runCatching { URI(if (jdbc) trimmed.removePrefix("jdbc:") else trimmed) }.getOrNull()
                ?: return null
            if (uri.scheme != "postgresql" && uri.scheme != "postgres") return null

            val parameters = queryParameters(uri.rawQuery).toMutableMap()
            val (urlUser, urlPassword) = credentials(uri.rawUserInfo)
            val resolvedUser = urlUser ?: parameters["user"] ?: user?.takeIf { it.isNotBlank() }
            val resolvedPassword = urlPassword ?: parameters["password"] ?: password?.takeIf { it.isNotBlank() }

            val host = uri.host ?: return null
            val port = if (uri.port < 0) 5432 else uri.port
            val database = uri.path.orEmpty().trimStart('/').takeIf { it.isNotBlank() } ?: return null

            val query = parameters
                .filterKeys { it != "user" && it != "password" }
                .map { (name, value) -> "${encode(name)}=${encode(value)}" }
                .plus(
                    listOfNotNull(
                        resolvedUser?.let { "user=${encode(it)}" },
                        resolvedPassword?.let { "password=${encode(it)}" },
                    ),
                )
                .joinToString("&")
            val base = "jdbc:postgresql://$host:$port/$database"
            return DatabaseSettings(
                jdbcUrl = if (query.isEmpty()) base else "$base?$query",
                user = resolvedUser,
                password = resolvedPassword,
            )
        }

        private fun credentials(rawUserInfo: String?): Pair<String?, String?> {
            val info = rawUserInfo?.takeIf { it.isNotBlank() } ?: return null to null
            val user = decode(info.substringBefore(':'))
            val password = info.substringAfter(':', "").takeIf { it.isNotEmpty() }?.let(::decode)
            return user to password
        }

        private fun queryParameters(rawQuery: String?): Map<String, String> =
            rawQuery
                ?.split('&')
                ?.filter { it.isNotBlank() }
                ?.associate { it.substringBefore('=') to it.substringAfter('=', "").let(::decode) }
                .orEmpty()

        private fun encode(value: String): String = URLEncoder.encode(value, Charsets.UTF_8)

        private fun decode(value: String): String = URLDecoder.decode(value, Charsets.UTF_8)
    }
}
