package com.crea.app

import android.content.Context
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

data class ServerConfig(
    val port: String = "8080",
    val path: String = "/audit"
)

class AuditRepository(context: Context) {

    companion object {
        const val SERVER_IP = "88.165.24.84"
        private const val PREFS_NAME = "crea_server_config"
        private const val KEY_PORT = "server_port"
        private const val KEY_PATH = "server_path"
    }

    private val appContext = context.applicationContext
    private val entriesFile = File(appContext.filesDir, "audit_entries.json")
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private val httpClient = OkHttpClient.Builder()
        .callTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun loadEntries(): List<AuditEntry> = withContext(Dispatchers.IO) {
        if (!entriesFile.exists()) {
            return@withContext emptyList()
        }

        runCatching {
            json.decodeFromString<List<AuditEntry>>(entriesFile.readText())
        }.getOrElse {
            emptyList()
        }
    }

    suspend fun upsertEntry(entry: AuditEntry): List<AuditEntry> = withContext(Dispatchers.IO) {
        val currentEntries = if (entriesFile.exists()) {
            runCatching {
                json.decodeFromString<List<AuditEntry>>(entriesFile.readText())
            }.getOrElse {
                emptyList()
            }
        } else {
            emptyList()
        }

        val updatedEntries = listOf(entry) + currentEntries.filterNot { it.id == entry.id }
        entriesFile.writeText(json.encodeToString(updatedEntries))
        updatedEntries
    }

    fun loadServerConfig(): ServerConfig {
        val port = prefs.getString(KEY_PORT, "8080") ?: "8080"
        val path = prefs.getString(KEY_PATH, "/audit") ?: "/audit"
        return ServerConfig(port = port, path = path)
    }

    fun saveServerConfig(config: ServerConfig) {
        prefs.edit()
            .putString(KEY_PORT, config.port)
            .putString(KEY_PATH, config.path)
            .apply()
    }

    suspend fun uploadEntry(entry: AuditEntry, config: ServerConfig): Result<String> = withContext(Dispatchers.IO) {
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

        val url = "http://$SERVER_IP:$portInt$normalizedPath"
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
        }
    }
}
