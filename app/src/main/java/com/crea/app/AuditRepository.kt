package com.crea.app

import android.content.Context
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

const val DEFAULT_SERVER_IP = "88.182.176.125"

data class ServerConfig(
    val host: String = DEFAULT_SERVER_IP,
    val port: String = "32779",
    val path: String = "/audit"
)

data class AuthUser(
    val id: Int,
    val name: String,
    val email: String
)

data class AuthSession(
    val token: String,
    val user: AuthUser,
    val trial: TrialStatus? = null
)

data class TrialStatus(
    val trialDays: Int = 15,
    val startedAt: Long? = null,
    val expiresAt: Long? = null,
    val remainingSeconds: Long = 0L,
    val active: Boolean = true,
    val bypass: Boolean = false
)

data class MePayload(
    val user: AuthUser,
    val trial: TrialStatus? = null
)

data class AuditReportPayload(
    val entryId: String,
    val status: String,
    val message: String?,
    val generatedAt: String?,
    val report: JsonObject?,
    val pdfUrl: String?,
    val pdfAvailable: Boolean,
    val xmlUrl: String?,
    val xmlAvailable: Boolean,
    val dossierUrl: String?,
    val dossierAvailable: Boolean
)

class TrialExpiredException(
    message: String,
    val trial: TrialStatus? = null
) : IOException(message)

class AuditRepository(context: Context) {

    companion object {
        const val SERVER_IP = DEFAULT_SERVER_IP
        private const val ACCOUNT_API_PORT = "32777"

        private const val PREFS_NAME = "crea_account_prefs"
        private const val KEY_SERVER_HOST = "server_host"
        private const val KEY_SERVER_PORT = "server_port"
        private const val KEY_SERVER_PATH = "server_path"
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_AUTH_USER_ID = "auth_user_id"
        private const val KEY_AUTH_USER_NAME = "auth_user_name"
        private const val KEY_AUTH_USER_EMAIL = "auth_user_email"
    }

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private val httpClient = OkHttpClient.Builder()
        .callTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun accountApiBaseUrl(): String = "http://$SERVER_IP:$ACCOUNT_API_PORT"

    private fun accountApiUrl(path: String): String {
        val normalized = if (path.startsWith("/")) path else "/$path"
        return "${accountApiBaseUrl()}$normalized"
    }

    private fun loadSavedServerHost(): String {
        return prefs.getString(KEY_SERVER_HOST, SERVER_IP)?.trim().orEmpty().ifBlank { SERVER_IP }
    }

    private fun saveServerHost(host: String) {
        val normalizedHost = host.trim().ifBlank { SERVER_IP }
        prefs.edit()
            .putString(KEY_SERVER_HOST, normalizedHost)
            .apply()
    }

    private fun queryParam(value: String): String {
        return URLEncoder.encode(value, Charsets.UTF_8.name())
    }

    private fun resolveApiUrl(urlOrPath: String): String {
        if (urlOrPath.startsWith("http://") || urlOrPath.startsWith("https://")) {
            return urlOrPath
        }
        return accountApiUrl(urlOrPath)
    }

    private fun requestBodyForMethod(method: String, body: JsonElement?): okhttp3.RequestBody? {
        val requiresBody = method.equals("POST", ignoreCase = true) ||
            method.equals("PUT", ignoreCase = true) ||
            method.equals("PATCH", ignoreCase = true)
        if (!requiresBody) return null

        val payload = body?.toString() ?: "{}"
        return payload.toRequestBody("application/json; charset=utf-8".toMediaType())
    }

    private fun parseApiError(body: String, statusCode: Int): IOException {
        val payload = runCatching { json.parseToJsonElement(body) as? JsonObject }.getOrNull()
        val message = payload
            ?.get("error")
            ?.jsonPrimitive
            ?.contentOrNull
            ?: "HTTP $statusCode"
        val code = payload
            ?.get("code")
            ?.jsonPrimitive
            ?.contentOrNull
            .orEmpty()

        if (statusCode == 402 && code == "TRIAL_EXPIRED") {
            val trial = parseTrial(payload?.get("trial") as? JsonObject)
            return TrialExpiredException(message, trial)
        }

        return IOException(message)
    }

    private fun rootCause(error: Throwable): Throwable {
        var current = error
        while (current.cause != null && current.cause !== current) {
            current = current.cause!!
        }
        return current
    }

    private fun decorateNetworkError(error: IOException, targetUrl: String): IOException {
        val cause = rootCause(error)
        val message = when (cause) {
            is UnknownHostException -> {
                "Hôte introuvable pour $targetUrl."
            }
            is SocketTimeoutException -> {
                "Connexion impossible vers $targetUrl. Vérifiez que le port distant répond."
            }
            is ConnectException -> {
                val raw = cause.message.orEmpty().lowercase()
                if ("timed out" in raw || "timeout" in raw) {
                    if (targetUrl.startsWith(accountApiBaseUrl())) {
                        "Connexion impossible vers $targetUrl. Le backend répond localement sur le port 7778: vérifiez la redirection/NAT externe 32777 -> 7778 et l'ouverture du port sur la box ou le pare-feu."
                    } else {
                        "Connexion impossible vers $targetUrl. Vérifiez que le serveur d'audit écoute bien sur ce port et qu'aucun pare-feu ne le bloque."
                    }
                } else {
                    "Connexion refusée par $targetUrl. Vérifiez que le service est démarré et écoute sur le bon port."
                }
            }
            else -> null
        }

        return if (message.isNullOrBlank()) error else IOException(message, error)
    }

    private fun parseTrial(payload: JsonObject?): TrialStatus? {
        if (payload == null) return null

        val trialDays = payload["trial_days"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 15
        val startedAt = payload["started_at"]?.jsonPrimitive?.contentOrNull?.toLongOrNull()
        val expiresAt = payload["expires_at"]?.jsonPrimitive?.contentOrNull?.toLongOrNull()
        val remainingSecondsRaw = payload["remaining_seconds"]?.jsonPrimitive?.contentOrNull?.toLongOrNull() ?: 0L
        val remainingSeconds = remainingSecondsRaw.coerceAtLeast(0L)
        val active = payload["active"]?.jsonPrimitive?.contentOrNull?.toBooleanStrictOrNull()
            ?: (remainingSeconds > 0L)
        val bypass = payload["bypass"]?.jsonPrimitive?.contentOrNull?.toBooleanStrictOrNull() ?: false

        return TrialStatus(
            trialDays = trialDays,
            startedAt = startedAt,
            expiresAt = expiresAt,
            remainingSeconds = remainingSeconds,
            active = active,
            bypass = bypass
        )
    }

    private fun parseUser(payload: JsonObject): AuthUser {
        val id = payload["id"]?.jsonPrimitive?.contentOrNull?.toIntOrNull()
            ?: throw IOException("Utilisateur invalide")
        val name = payload["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val email = payload["email"]?.jsonPrimitive?.contentOrNull.orEmpty()
        if (name.isBlank() || email.isBlank()) {
            throw IOException("Utilisateur invalide")
        }
        return AuthUser(id = id, name = name, email = email)
    }

    private fun parseAuthSession(payload: JsonObject): AuthSession {
        val token = payload["token"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val userObject = payload["user"]?.jsonObject
            ?: throw IOException("Réponse d'authentification invalide")
        val trial = parseTrial(payload["trial"] as? JsonObject)

        if (token.isBlank()) {
            throw IOException("Token manquant")
        }

        return AuthSession(token = token, user = parseUser(userObject), trial = trial)
    }

    private fun saveAuthSession(session: AuthSession) {
        prefs.edit()
            .putString(KEY_AUTH_TOKEN, session.token)
            .putInt(KEY_AUTH_USER_ID, session.user.id)
            .putString(KEY_AUTH_USER_NAME, session.user.name)
            .putString(KEY_AUTH_USER_EMAIL, session.user.email)
            .apply()
    }

    private suspend fun requestJson(
        method: String,
        path: String,
        body: JsonElement? = null,
        token: String? = null
    ): Result<JsonObject> = withContext(Dispatchers.IO) {
        runCatching {
            val requestBuilder = Request.Builder()
                .url(accountApiUrl(path))
                .method(method, requestBodyForMethod(method, body))

            if (!token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
            if (body != null) {
                requestBuilder.header("Content-Type", "application/json")
            }

            val request = requestBuilder.build()
            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw parseApiError(rawBody, response.code)
                }

                if (rawBody.isBlank()) {
                    JsonObject(emptyMap())
                } else {
                    val parsed = json.parseToJsonElement(rawBody)
                    if (parsed is JsonObject) {
                        parsed
                    } else {
                        JsonObject(mapOf("data" to parsed))
                    }
                }
            }
        }.recoverCatching { error ->
            if (error is IOException) {
                throw decorateNetworkError(error, accountApiUrl(path))
            }
            throw error
        }
    }

    fun loadSavedAuthSession(): AuthSession? {
        val token = prefs.getString(KEY_AUTH_TOKEN, null).orEmpty()
        val id = if (prefs.contains(KEY_AUTH_USER_ID)) prefs.getInt(KEY_AUTH_USER_ID, -1) else -1
        val name = prefs.getString(KEY_AUTH_USER_NAME, null).orEmpty()
        val email = prefs.getString(KEY_AUTH_USER_EMAIL, null).orEmpty()

        if (token.isBlank() || id <= 0 || name.isBlank() || email.isBlank()) {
            return null
        }

        return AuthSession(
            token = token,
            user = AuthUser(id = id, name = name, email = email)
        )
    }

    fun clearAuthSession() {
        prefs.edit()
            .remove(KEY_AUTH_TOKEN)
            .remove(KEY_AUTH_USER_ID)
            .remove(KEY_AUTH_USER_NAME)
            .remove(KEY_AUTH_USER_EMAIL)
            .apply()
    }

    suspend fun signup(name: String, email: String, password: String): Result<AuthSession> {
        val payload = buildJsonObject {
            put("name", JsonPrimitive(name.trim()))
            put("email", JsonPrimitive(email.trim().lowercase()))
            put("password", JsonPrimitive(password))
        }

        return requestJson(method = "POST", path = "/api/signup", body = payload)
            .mapCatching { response ->
                parseAuthSession(response).also(::saveAuthSession)
            }
    }

    suspend fun login(email: String, password: String): Result<AuthSession> {
        val payload = buildJsonObject {
            put("email", JsonPrimitive(email.trim().lowercase()))
            put("password", JsonPrimitive(password))
        }

        return requestJson(method = "POST", path = "/api/login", body = payload)
            .mapCatching { response ->
                parseAuthSession(response).also(::saveAuthSession)
            }
    }

    suspend fun fetchMe(token: String): Result<MePayload> {
        return requestJson(method = "GET", path = "/api/me", token = token)
            .mapCatching { response ->
                MePayload(
                    user = parseUser(response["user"]?.jsonObject ?: throw IOException("Réponse utilisateur invalide")),
                    trial = parseTrial(response["trial"] as? JsonObject)
                )
            }
    }

    suspend fun logout(token: String): Result<Unit> {
        return requestJson(method = "POST", path = "/api/logout", token = token)
            .map { Unit }
    }

    suspend fun loadEntries(token: String): Result<List<AuditEntry>> {
        return requestJson(method = "GET", path = "/api/entries", token = token)
            .mapCatching { response ->
                val entriesElement = response["entries"] ?: return@mapCatching emptyList()
                json.decodeFromJsonElement<List<AuditEntry>>(entriesElement)
            }
    }

    suspend fun upsertEntry(token: String, entry: AuditEntry): Result<Unit> {
        val payload = buildJsonObject {
            put("entry", json.encodeToJsonElement(entry))
        }

        return requestJson(method = "POST", path = "/api/entries", body = payload, token = token)
            .map { Unit }
    }

    suspend fun loadServerConfig(token: String): Result<ServerConfig> {
        return requestJson(method = "GET", path = "/api/server-config", token = token)
            .mapCatching { response ->
                ServerConfig(
                    host = loadSavedServerHost(),
                    port = response["port"]?.jsonPrimitive?.contentOrNull ?: "32779",
                    path = response["path"]?.jsonPrimitive?.contentOrNull ?: "/audit"
                )
            }
    }

    suspend fun saveServerConfig(token: String, config: ServerConfig): Result<ServerConfig> {
        saveServerHost(config.host)
        val payload = buildJsonObject {
            put("port", JsonPrimitive(config.port.trim()))
            put("path", JsonPrimitive(config.path.trim()))
        }

        return requestJson(method = "PUT", path = "/api/server-config", body = payload, token = token)
            .mapCatching { response ->
                ServerConfig(
                    host = config.host.trim().ifBlank { SERVER_IP },
                    port = response["port"]?.jsonPrimitive?.contentOrNull ?: config.port,
                    path = response["path"]?.jsonPrimitive?.contentOrNull ?: config.path
                )
            }
    }

    suspend fun fetchAuditReport(token: String, entryId: String): Result<AuditReportPayload> {
        val path = "/api/audit-report?entry_id=${queryParam(entryId)}"
        return requestJson(method = "GET", path = path, token = token)
            .mapCatching { response ->
                val status = response["status"]?.jsonPrimitive?.contentOrNull ?: "processing"
                val message = response["message"]?.jsonPrimitive?.contentOrNull
                val generatedAt = response["generated_at"]?.jsonPrimitive?.contentOrNull
                val report = response["report"]?.jsonObject
                val pdfAvailable = response["pdf_available"]?.jsonPrimitive?.contentOrNull
                    ?.toBooleanStrictOrNull() ?: false
                val pdfUrlRaw = response["pdf_url"]?.jsonPrimitive?.contentOrNull
                val pdfUrl = if (pdfUrlRaw.isNullOrBlank()) null else resolveApiUrl(pdfUrlRaw)
                val xmlAvailable = response["xml_available"]?.jsonPrimitive?.contentOrNull
                    ?.toBooleanStrictOrNull() ?: false
                val xmlUrlRaw = response["xml_url"]?.jsonPrimitive?.contentOrNull
                val xmlUrl = if (xmlUrlRaw.isNullOrBlank()) null else resolveApiUrl(xmlUrlRaw)
                val dossierAvailable = response["dossier_available"]?.jsonPrimitive?.contentOrNull
                    ?.toBooleanStrictOrNull() ?: false
                val dossierUrlRaw = response["dossier_url"]?.jsonPrimitive?.contentOrNull
                val dossierUrl = if (dossierUrlRaw.isNullOrBlank()) null else resolveApiUrl(dossierUrlRaw)
                val responseEntryId = response["entry_id"]?.jsonPrimitive?.contentOrNull ?: entryId

                AuditReportPayload(
                    entryId = responseEntryId,
                    status = status,
                    message = message,
                    generatedAt = generatedAt,
                    report = report,
                    pdfUrl = pdfUrl,
                    pdfAvailable = pdfAvailable,
                    xmlUrl = xmlUrl,
                    xmlAvailable = xmlAvailable,
                    dossierUrl = dossierUrl,
                    dossierAvailable = dossierAvailable
                )
            }
    }

    suspend fun uploadEntry(entry: AuditEntry, config: ServerConfig): Result<String> = withContext(Dispatchers.IO) {
        val host = config.host.trim().ifBlank { SERVER_IP }
        val portInt = config.port.toIntOrNull()
            ?: return@withContext Result.failure(IOException("Port invalide"))
        if (portInt !in 1..65535) {
            return@withContext Result.failure(IOException("Port hors plage (1..65535)"))
        }

        val normalizedPath = when {
            config.path.isBlank() -> "/audit"
            config.path.startsWith("/") -> config.path
            else -> "/${config.path}"
        }

        val url = "http://$host:$portInt$normalizedPath"
        val body = json.encodeToString(entry)
            .toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        runCatching {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("HTTP ${response.code}")
                }
                response.body?.string().orEmpty()
            }
        }.recoverCatching { error ->
            if (error is IOException) {
                throw decorateNetworkError(error, url)
            }
            throw error
        }
    }
}
