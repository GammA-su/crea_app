package com.crea.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

data class AppUiState(
    val entries: List<AuditEntry> = emptyList(),
    val isSaving: Boolean = false,
    val message: String? = null,
    val serverPort: String = "8080",
    val serverPath: String = "/audit"
)

class AuditViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuditRepository(application)

    var uiState by mutableStateOf(AppUiState())
        private set

    init {
        val config = repository.loadServerConfig()
        uiState = uiState.copy(serverPort = config.port, serverPath = config.path)

        viewModelScope.launch {
            uiState = uiState.copy(entries = repository.loadEntries())
        }
    }

    fun updateServerPort(value: String) {
        uiState = uiState.copy(serverPort = value)
    }

    fun updateServerPath(value: String) {
        uiState = uiState.copy(serverPath = value)
    }

    fun dismissMessage() {
        uiState = uiState.copy(message = null)
    }

    fun saveEntry(entry: AuditEntry) {
        if (uiState.isSaving) return

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, message = null)

            val config = ServerConfig(
                port = uiState.serverPort.trim(),
                path = uiState.serverPath.trim()
            )
            repository.saveServerConfig(config)

            val updatedEntries = repository.insertEntry(entry)
            val uploadResult = repository.uploadEntry(entry, config)

            val message = if (uploadResult.isSuccess) {
                "Entrée sauvegardée et envoyée au serveur."
            } else {
                val err = uploadResult.exceptionOrNull()?.message ?: "Erreur inconnue"
                "Entrée sauvegardée localement. Envoi échoué: $err"
            }

            uiState = uiState.copy(
                entries = updatedEntries,
                isSaving = false,
                message = message
            )
        }
    }
}
