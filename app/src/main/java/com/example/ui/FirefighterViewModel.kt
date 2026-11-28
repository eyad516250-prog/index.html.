package com.example.ui

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AllowlistStore
import com.example.data.FirefighterRepository
import com.example.model.FirefighterConnectionConfig
import com.example.model.FirefighterMissionTelemetry
import com.example.model.FirefighterProfile
import com.example.model.FirefighterRole
import com.example.model.FirefighterThresholds
import com.example.model.PortalSection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class FirefighterAuthUiState(
    val allowlist: Set<String> = emptySet(),
    val supervisorEmails: Set<String> = emptySet(),
    val signedInEmail: String? = null,
    val invalidEmailFormat: Boolean = false,
    val accessDeniedMessage: Boolean = false
) {
    val isSignedInSupervisor: Boolean
        get() = signedInEmail != null && supervisorEmails.contains(signedInEmail)
}

data class FirefighterPortalUiState(
    val profilesByEmail: Map<String, FirefighterProfile> = emptyMap(),
    val selectedFirefighterEmail: String = "",
    val config: FirefighterConnectionConfig = FirefighterConnectionConfig(),
    val thresholds: FirefighterThresholds = FirefighterThresholds(),
    val telemetry: FirefighterMissionTelemetry = FirefighterMissionTelemetry(),
    val isRefreshing: Boolean = false,
    val urlValidationError: Boolean = false,
    val permissionDeniedNotice: Boolean = false
) {
    fun activeProfile(): FirefighterProfile {
        val target = selectedFirefighterEmail.trim().lowercase(Locale.ROOT)
        return profilesByEmail[target] ?: FirefighterProfile(email = target)
    }

    fun canEditSelectedProfile(signedInEmail: String?, isSupervisor: Boolean): Boolean {
        if (signedInEmail.isNullOrBlank()) return false
        val target = selectedFirefighterEmail.trim().lowercase(Locale.ROOT)
        return isSupervisor || signedInEmail.equals(target, ignoreCase = true)
    }
}

class FirefighterViewModel(application: Application) : AndroidViewModel(application) {

    private val allowlistStore = AllowlistStore(application.applicationContext)
    private val repository = FirefighterRepository(application.applicationContext)

    private val _authState = MutableStateFlow(FirefighterAuthUiState())
    val authState: StateFlow<FirefighterAuthUiState> = _authState.asStateFlow()

    private val _portalState = MutableStateFlow(FirefighterPortalUiState())
    val portalState: StateFlow<FirefighterPortalUiState> = _portalState.asStateFlow()

    init {
        viewModelScope.launch {
            allowlistStore.observeAllowlist(PortalSection.FIREFIGHTERS).collect { list ->
                _authState.update { it.copy(allowlist = list) }
                val signed = _authState.value.signedInEmail
                if (signed != null && !list.contains(signed)) {
                    signOut()
                }
            }
        }
        viewModelScope.launch {
            repository.supervisorEmails.collect { sups ->
                _authState.update { it.copy(supervisorEmails = sups) }
            }
        }
        viewModelScope.launch {
            repository.profilesMap.collect { map ->
                _portalState.update { it.copy(profilesByEmail = map) }
            }
        }
        viewModelScope.launch {
            repository.connectionConfig.collect { cfg ->
                _portalState.update { it.copy(config = cfg) }
            }
        }
        viewModelScope.launch {
            repository.thresholds.collect { th ->
                _portalState.update { it.copy(thresholds = th) }
            }
        }
    }

    fun clearAuthFeedback() {
        _authState.update {
            it.copy(invalidEmailFormat = false, accessDeniedMessage = false)
        }
    }

    fun attemptSignIn(rawEmail: String) {
        val email = rawEmail.trim().lowercase(Locale.ROOT)
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authState.update {
                it.copy(invalidEmailFormat = true, accessDeniedMessage = false)
            }
            return
        }

        if (_authState.value.allowlist.contains(email)) {
            _authState.update {
                it.copy(
                    signedInEmail = email,
                    invalidEmailFormat = false,
                    accessDeniedMessage = false
                )
            }
            _portalState.update {
                it.copy(
                    selectedFirefighterEmail = email,
                    permissionDeniedNotice = false
                )
            }
            refreshTelemetry()
        } else {
            _authState.update {
                it.copy(
                    signedInEmail = null,
                    invalidEmailFormat = false,
                    accessDeniedMessage = true
                )
            }
        }
    }

    fun signOut() {
        _authState.update {
            it.copy(
                signedInEmail = null,
                invalidEmailFormat = false,
                accessDeniedMessage = false
            )
        }
        _portalState.update {
            it.copy(
                selectedFirefighterEmail = "",
                telemetry = FirefighterMissionTelemetry(),
                permissionDeniedNotice = false
            )
        }
    }

    fun addAllowlistEmail(rawEmail: String, role: FirefighterRole): Boolean {
        val email = rawEmail.trim().lowercase(Locale.ROOT)
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) return false
        viewModelScope.launch {
            allowlistStore.addEmail(PortalSection.FIREFIGHTERS, email)
            repository.setEmailRole(email, role)
        }
        return true
    }

    fun removeAllowlistEmail(email: String) {
        val normalized = email.trim().lowercase(Locale.ROOT)
        viewModelScope.launch {
            allowlistStore.removeEmail(PortalSection.FIREFIGHTERS, normalized)
            repository.removeEmailMetadata(normalized)
            if (_authState.value.signedInEmail == normalized) {
                signOut()
            }
        }
    }

    fun selectTeamFirefighter(email: String) {
        val normalized = email.trim().lowercase(Locale.ROOT)
        val auth = _authState.value
        if (auth.signedInEmail == null || !auth.allowlist.contains(normalized)) return
        _portalState.update {
            it.copy(selectedFirefighterEmail = normalized, permissionDeniedNotice = false)
        }
        refreshTelemetry()
    }

    fun saveProfile(updated: FirefighterProfile): Boolean {
        val auth = _authState.value
        val portal = _portalState.value
        if (!portal.canEditSelectedProfile(auth.signedInEmail, auth.isSignedInSupervisor)) {
            _portalState.update { it.copy(permissionDeniedNotice = true) }
            return false
        }
        _portalState.update { it.copy(permissionDeniedNotice = false) }
        val role = if (auth.supervisorEmails.contains(updated.email.lowercase(Locale.ROOT))) {
            FirefighterRole.SUPERVISOR
        } else {
            FirefighterRole.FIREFIGHTER
        }
        viewModelScope.launch {
            repository.saveProfile(updated.copy(role = role))
        }
        return true
    }

    fun saveProfilePhoto(rawUri: String) {
        val auth = _authState.value
        val portal = _portalState.value
        if (!portal.canEditSelectedProfile(auth.signedInEmail, auth.isSignedInSupervisor)) {
            _portalState.update { it.copy(permissionDeniedNotice = true) }
            return
        }
        val targetEmail = portal.selectedFirefighterEmail
        if (targetEmail.isBlank()) return
        viewModelScope.launch {
            repository.persistProfilePhoto(targetEmail, rawUri)
        }
    }

    fun saveConnectionAndThresholds(
        newConfig: FirefighterConnectionConfig,
        newThresholds: FirefighterThresholds
    ): Boolean {
        val auth = _authState.value
        if (auth.signedInEmail == null) return false
        if (!repository.isValidHttpUrl(newConfig.serverApiUrl) ||
            !repository.isValidHttpUrl(newConfig.esp32CamUrl)
        ) {
            _portalState.update { it.copy(urlValidationError = true) }
            return false
        }
        _portalState.update { it.copy(urlValidationError = false) }
        viewModelScope.launch {
            repository.saveConnectionConfig(newConfig)
            repository.saveThresholds(newThresholds)
            refreshTelemetryInternal(newConfig, newThresholds)
        }
        return true
    }

    fun clearUrlError() {
        _portalState.update { it.copy(urlValidationError = false) }
    }

    fun refreshTelemetry() {
        val portal = _portalState.value
        refreshTelemetryInternal(portal.config, portal.thresholds)
    }

    private fun refreshTelemetryInternal(
        config: FirefighterConnectionConfig,
        thresholds: FirefighterThresholds
    ) {
        val auth = _authState.value
        val signedIn = auth.signedInEmail ?: return
        val portal = _portalState.value
        val targetEmail = portal.selectedFirefighterEmail.ifBlank { signedIn }
        val activeProfile = portal.profilesByEmail[targetEmail] ?: FirefighterProfile(email = targetEmail)

        _portalState.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            val result = repository.fetchMissionTelemetry(
                signedInEmail = signedIn,
                allowlist = auth.allowlist,
                activeTargetEmail = targetEmail,
                activeProfile = activeProfile,
                config = config,
                thresholds = thresholds
            )
            _portalState.update {
                it.copy(telemetry = result, isRefreshing = false)
            }
        }
    }
}
