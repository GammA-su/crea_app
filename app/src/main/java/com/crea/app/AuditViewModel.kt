package com.crea.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.serialization.json.JsonObject
import kotlinx.coroutines.launch

enum class AuthMode {
    SIGNUP,
    LOGIN
}

data class AppUiState(
    val entries: List<AuditEntry> = emptyList(),
    val isSaving: Boolean = false,
    val message: String? = null,
    val serverHost: String = AuditRepository.SERVER_IP,
    val serverPort: String = "32779",
    val serverPath: String = "/audit",
    val isAuthenticated: Boolean = false,
    val currentUserName: String = "",
    val currentUserEmail: String = "",
    val authMode: AuthMode = AuthMode.SIGNUP,
    val authName: String = "",
    val authEmail: String = "",
    val authPassword: String = "",
    val authMessage: String? = null,
    val isAuthBusy: Boolean = true,
    val trial: TrialStatus? = null,
    val isTrialExpired: Boolean = false,
    val auditByEntryId: Map<String, AuditDetailUiState> = emptyMap()
)

data class AuditDetailUiState(
    val isLoading: Boolean = false,
    val status: String = "idle",
    val message: String? = null,
    val generatedAt: String? = null,
    val report: JsonObject? = null,
    val pdfUrl: String? = null,
    val pdfAvailable: Boolean = false,
    val xmlUrl: String? = null,
    val xmlAvailable: Boolean = false,
    val dossierUrl: String? = null,
    val dossierAvailable: Boolean = false
)

class AuditViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuditRepository(application)

    var uiState by mutableStateOf(AppUiState())
        private set

    init {
        bootstrapSession()
    }

    private fun currentToken(): String? = repository.loadSavedAuthSession()?.token
    private fun trialIsExpired(trial: TrialStatus?): Boolean = trial?.bypass != true && trial?.active == false

    private fun setTrialExpiredState(user: AuthUser, trial: TrialStatus?, message: String? = null) {
        uiState = uiState.copy(
            isAuthBusy = false,
            isAuthenticated = true,
            currentUserName = user.name,
            currentUserEmail = user.email,
            trial = trial?.copy(active = false, remainingSeconds = 0L)
                ?: uiState.trial?.copy(active = false, remainingSeconds = 0L)
                ?: TrialStatus(active = false, remainingSeconds = 0L),
            isTrialExpired = true,
            authPassword = "",
            authMessage = null,
            message = message ?: "Votre essai de 15 jours est expiré. Passez à une offre payante pour continuer."
        )
    }

    private fun tryHandleTrialExpired(error: Throwable?, user: AuthUser): Boolean {
        val trialError = error as? TrialExpiredException ?: return false
        setTrialExpiredState(user = user, trial = trialError.trial, message = trialError.message)
        return true
    }

    private fun bootstrapSession() {
        viewModelScope.launch {
            uiState = uiState.copy(isAuthBusy = true)

            val savedSession = repository.loadSavedAuthSession()
            if (savedSession == null) {
                uiState = uiState.copy(
                    isAuthBusy = false,
                    isAuthenticated = false,
                    authMode = AuthMode.SIGNUP,
                    trial = null,
                    isTrialExpired = false
                )
                return@launch
            }

            val meResult = repository.fetchMe(savedSession.token)
            if (meResult.isFailure) {
                if (tryHandleTrialExpired(meResult.exceptionOrNull(), savedSession.user)) {
                    return@launch
                }
                repository.clearAuthSession()
                uiState = uiState.copy(
                    isAuthBusy = false,
                    isAuthenticated = false,
                    authMode = AuthMode.LOGIN,
                    authEmail = savedSession.user.email,
                    authMessage = "Session expirée. Veuillez vous reconnecter.",
                    trial = null,
                    isTrialExpired = false
                )
                return@launch
            }

            val mePayload = meResult.getOrNull()!!
            val user = mePayload.user
            val trial = mePayload.trial
            if (trialIsExpired(trial)) {
                setTrialExpiredState(user = user, trial = trial)
                return@launch
            }
            val entriesResult = repository.loadEntries(savedSession.token)
            val configResult = repository.loadServerConfig(savedSession.token)

            if (tryHandleTrialExpired(entriesResult.exceptionOrNull(), user)) return@launch
            if (tryHandleTrialExpired(configResult.exceptionOrNull(), user)) return@launch

            val entries = entriesResult.getOrElse { emptyList() }
            val config = configResult.getOrElse { ServerConfig() }

            val loadingMessage = when {
                entriesResult.isFailure && configResult.isFailure -> {
                    "Connecté, mais chargement des données impossible."
                }
                entriesResult.isFailure -> {
                    "Connecté, mais chargement des entrées impossible."
                }
                configResult.isFailure -> {
                    "Connecté, mais chargement de la configuration serveur impossible."
                }
                else -> null
            }

            uiState = uiState.copy(
                isAuthBusy = false,
                isAuthenticated = true,
                currentUserName = user.name,
                currentUserEmail = user.email,
                entries = entries,
                serverHost = config.host,
                serverPort = config.port,
                serverPath = config.path,
                message = loadingMessage,
                trial = trial,
                isTrialExpired = false,
                auditByEntryId = emptyMap()
            )
        }
    }

    fun refreshSessionStatus() {
        if (uiState.isAuthBusy) return
        bootstrapSession()
    }

    fun updateServerPort(value: String) {
        uiState = uiState.copy(serverPort = value)
    }

    fun updateServerHost(value: String) {
        uiState = uiState.copy(serverHost = value)
    }

    fun updateServerPath(value: String) {
        uiState = uiState.copy(serverPath = value)
    }

    fun updateAuthMode(mode: AuthMode) {
        uiState = uiState.copy(authMode = mode, authMessage = null)
    }

    fun updateAuthName(value: String) {
        uiState = uiState.copy(authName = value)
    }

    fun updateAuthEmail(value: String) {
        uiState = uiState.copy(authEmail = value)
    }

    fun updateAuthPassword(value: String) {
        uiState = uiState.copy(authPassword = value)
    }

    fun dismissAuthMessage() {
        uiState = uiState.copy(authMessage = null)
    }

    fun submitAuth() {
        if (uiState.isAuthBusy) return

        val mode = uiState.authMode
        val name = uiState.authName.trim()
        val email = uiState.authEmail.trim()
        val password = uiState.authPassword

        if (email.isBlank() || password.isBlank() || (mode == AuthMode.SIGNUP && name.isBlank())) {
            uiState = uiState.copy(authMessage = "Merci de renseigner tous les champs obligatoires.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isAuthBusy = true, authMessage = null, message = null)

            val authResult = when (mode) {
                AuthMode.SIGNUP -> repository.signup(name = name, email = email, password = password)
                AuthMode.LOGIN -> repository.login(email = email, password = password)
            }

            if (authResult.isFailure) {
                val savedSession = repository.loadSavedAuthSession()
                if (savedSession != null && tryHandleTrialExpired(authResult.exceptionOrNull(), savedSession.user)) {
                    return@launch
                }
                val err = authResult.exceptionOrNull()?.message ?: "Erreur d'authentification"
                uiState = uiState.copy(isAuthBusy = false, authMessage = err)
                return@launch
            }

            val session = authResult.getOrNull()!!
            if (trialIsExpired(session.trial)) {
                setTrialExpiredState(user = session.user, trial = session.trial)
                return@launch
            }
            val entriesResult = repository.loadEntries(session.token)
            val configResult = repository.loadServerConfig(session.token)

            if (tryHandleTrialExpired(entriesResult.exceptionOrNull(), session.user)) return@launch
            if (tryHandleTrialExpired(configResult.exceptionOrNull(), session.user)) return@launch

            val entries = entriesResult.getOrElse { emptyList() }
            val config = configResult.getOrElse { ServerConfig() }
            val loadingMessage = when {
                entriesResult.isFailure && configResult.isFailure -> {
                    "Connexion ok, mais chargement des données impossible."
                }
                entriesResult.isFailure -> {
                    "Connexion ok, mais chargement des entrées impossible."
                }
                configResult.isFailure -> {
                    "Connexion ok, mais chargement de la configuration serveur impossible."
                }
                else -> null
            }

            uiState = uiState.copy(
                isAuthBusy = false,
                isAuthenticated = true,
                currentUserName = session.user.name,
                currentUserEmail = session.user.email,
                entries = entries,
                serverHost = config.host,
                serverPort = config.port,
                serverPath = config.path,
                authPassword = "",
                authMessage = null,
                message = loadingMessage,
                trial = session.trial,
                isTrialExpired = false,
                auditByEntryId = emptyMap()
            )
        }
    }

    fun logout() {
        if (uiState.isAuthBusy) return

        viewModelScope.launch {
            uiState = uiState.copy(isAuthBusy = true)
            val token = currentToken()
            if (!token.isNullOrBlank()) {
                repository.logout(token)
            }
            repository.clearAuthSession()

            uiState = uiState.copy(
                isAuthBusy = false,
                isAuthenticated = false,
                entries = emptyList(),
                isSaving = false,
                message = null,
                currentUserName = "",
                currentUserEmail = "",
                serverHost = AuditRepository.SERVER_IP,
                serverPort = "32779",
                serverPath = "/audit",
                authMode = AuthMode.LOGIN,
                authName = "",
                authPassword = "",
                authMessage = null,
                trial = null,
                isTrialExpired = false,
                auditByEntryId = emptyMap()
            )
        }
    }

    private fun updateAuditState(entryId: String, newState: AuditDetailUiState) {
        uiState = uiState.copy(auditByEntryId = uiState.auditByEntryId + (entryId to newState))
    }

    fun loadAuditReport(entryId: String, forceRefresh: Boolean = false) {
        if (entryId.isBlank()) return

        val token = currentToken()
        if (token.isNullOrBlank()) {
            updateAuditState(
                entryId,
                AuditDetailUiState(
                    status = "error",
                    message = "Veuillez vous reconnecter pour consulter l'audit."
                )
            )
            return
        }

        val current = uiState.auditByEntryId[entryId]
        if (current?.isLoading == true) return
        if (!forceRefresh && current?.status == "ready") return

        updateAuditState(
            entryId,
            (current ?: AuditDetailUiState()).copy(
                isLoading = true,
                message = if (current?.status == "processing") {
                    "Creation de l'audit en cours..."
                } else {
                    current?.message
                }
            )
        )

        viewModelScope.launch {
            val result = repository.fetchAuditReport(token = token, entryId = entryId)
            if (result.isFailure) {
                val savedSession = repository.loadSavedAuthSession()
                if (savedSession != null && tryHandleTrialExpired(result.exceptionOrNull(), savedSession.user)) {
                    return@launch
                }
                val err = result.exceptionOrNull()?.message ?: "Erreur de chargement de l'audit."
                updateAuditState(
                    entryId,
                    AuditDetailUiState(
                        isLoading = false,
                        status = "error",
                        message = err
                    )
                )
                return@launch
            }

            val payload = result.getOrNull()!!
            val displayMessage = when (payload.status.lowercase()) {
                "processing" -> payload.message ?: "Creation de l'audit en cours..."
                "error" -> payload.message ?: "Une erreur est survenue pendant la création de l'audit."
                "ready" -> payload.message ?: "Audit disponible."
                else -> payload.message
            }

            updateAuditState(
                entryId,
                AuditDetailUiState(
                    isLoading = false,
                    status = payload.status,
                    message = displayMessage,
                    generatedAt = payload.generatedAt,
                    report = payload.report,
                    pdfUrl = payload.pdfUrl,
                    pdfAvailable = payload.pdfAvailable,
                    xmlUrl = payload.xmlUrl,
                    xmlAvailable = payload.xmlAvailable,
                    dossierUrl = payload.dossierUrl,
                    dossierAvailable = payload.dossierAvailable
                )
            )
        }
    }

    fun dismissMessage() {
        uiState = uiState.copy(message = null)
    }

    fun saveEntry(entry: AuditEntry, isEdit: Boolean = false) {
        if (uiState.isSaving) return

        val token = currentToken()
        if (token.isNullOrBlank()) {
            uiState = uiState.copy(message = "Veuillez vous reconnecter.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, message = null)

            val config = ServerConfig(
                host = uiState.serverHost.trim(),
                port = uiState.serverPort.trim(),
                path = uiState.serverPath.trim()
            )

            val configResult = repository.saveServerConfig(token, config)
            if (configResult.isFailure) {
                val savedSession = repository.loadSavedAuthSession()
                if (savedSession != null && tryHandleTrialExpired(configResult.exceptionOrNull(), savedSession.user)) {
                    uiState = uiState.copy(isSaving = false)
                    return@launch
                }
                val err = configResult.exceptionOrNull()?.message ?: "Erreur inconnue"
                uiState = uiState.copy(
                    isSaving = false,
                    message = "Échec de sauvegarde de la configuration serveur: $err"
                )
                return@launch
            }

            val entryResult = repository.upsertEntry(token, entry)
            if (entryResult.isFailure) {
                val savedSession = repository.loadSavedAuthSession()
                if (savedSession != null && tryHandleTrialExpired(entryResult.exceptionOrNull(), savedSession.user)) {
                    uiState = uiState.copy(isSaving = false)
                    return@launch
                }
                val err = entryResult.exceptionOrNull()?.message ?: "Erreur inconnue"
                uiState = uiState.copy(
                    isSaving = false,
                    message = if (isEdit) {
                        "Échec de mise à jour de l'entrée: $err"
                    } else {
                        "Échec de sauvegarde de l'entrée: $err"
                    }
                )
                return@launch
            }

            val updatedEntries = listOf(entry) + uiState.entries.filterNot { it.id == entry.id }
            val uploadResult = repository.uploadEntry(entry, config)

            val message = if (uploadResult.isSuccess) {
                if (isEdit) {
                    "Entrée mise à jour et envoyée au serveur."
                } else {
                    "Entrée sauvegardée et envoyée au serveur."
                }
            } else {
                val err = uploadResult.exceptionOrNull()?.message ?: "Erreur inconnue"
                if (isEdit) {
                    "Entrée mise à jour sur le compte. Envoi DPE échoué: $err"
                } else {
                    "Entrée sauvegardée sur le compte. Envoi DPE échoué: $err"
                }
            }

            uiState = uiState.copy(
                entries = updatedEntries,
                isSaving = false,
                message = message,
                serverHost = config.host,
                serverPort = config.port,
                serverPath = config.path
            )
        }
    }
}
