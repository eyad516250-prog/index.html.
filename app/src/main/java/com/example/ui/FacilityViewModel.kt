package com.example.ui

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FacilityRepository
import com.example.data.OwnerAuthStore
import com.example.model.FacilityConnectionConfig
import com.example.model.FacilityTelemetrySnapshot
import com.example.model.FacilityThresholds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OwnerAuthUiState(
    val hasConfiguredPassword: Boolean = false,
    val signedInOwnerEmail: String? = null,
    val unauthorizedEmailError: Boolean = false,
    val invalidCredentialsError: Boolean = false,
    val invalidEmailFormatError: Boolean = false,
    val passwordTooShortError: Boolean = false,
    val passwordsMismatchError: Boolean = false,
    val passwordSetupSuccessNotice: Boolean = false
)

data class FacilityDashboardUiState(
    val config: FacilityConnectionConfig = FacilityConnectionConfig(),
    val thresholds: FacilityThresholds = FacilityThresholds(),
    val telemetry: FacilityTelemetrySnapshot = FacilityTelemetrySnapshot(),
    val isRefreshing: Boolean = false,
    val urlValidationError: Boolean = false
)

class FacilityViewModel(application: Application) : AndroidViewModel(application) {

    private val authStore = OwnerAuthStore(application.applicationContext)
    private val facilityRepo = FacilityRepository(application.applicationContext)

    private val _authState = MutableStateFlow(OwnerAuthUiState())
    val authState: StateFlow<OwnerAuthUiState> = _authState.asStateFlow()

    private val _dashboardState = MutableStateFlow(FacilityDashboardUiState())
    val dashboardState: StateFlow<FacilityDashboardUiState> = _dashboardState.asStateFlow()

    init {
        viewModelScope.launch {
            authStore.hasConfiguredPassword.collect { configured ->
                _authState.update { it.copy(hasConfiguredPassword = configured) }
            }
        }
        viewModelScope.launch {
            facilityRepo.connectionConfig.collect { cfg ->
                _dashboardState.update { it.copy(config = cfg) }
            }
        }
        viewModelScope.launch {
            facilityRepo.thresholds.collect { th ->
                _dashboardState.update { it.copy(thresholds = th) }
            }
        }
    }

    fun clearAuthErrors() {
        _authState.update {
            it.copy(
                unauthorizedEmailError = false,
                invalidCredentialsError = false,
                invalidEmailFormatError = false,
                passwordTooShortError = false,
                passwordsMismatchError = false,
                passwordSetupSuccessNotice = false
            )
        }
    }

    fun signIn(rawEmail: String, rawPassword: String) {
        val email = rawEmail.trim()
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authState.update {
                it.copy(
                    invalidEmailFormatError = true,
                    unauthorizedEmailError = false,
                    invalidCredentialsError = false
                )
            }
            return
        }
        if (!authStore.isAuthorizedEmail(email)) {
            _authState.update {
                it.copy(
                    unauthorizedEmailError = true,
                    invalidEmailFormatError = false,
                    invalidCredentialsError = false,
                    signedInOwnerEmail = null
                )
            }
            return
        }

        val chars = rawPassword.toCharArray()
        viewModelScope.launch {
            val verified = authStore.verifyOwnerCredentials(email, chars)
            chars.fill('\u0000')
            if (verified) {
                _authState.update {
                    it.copy(
                        signedInOwnerEmail = OwnerAuthStore.AUTHORIZED_OWNER_EMAIL,
                        unauthorizedEmailError = false,
                        invalidCredentialsError = false,
                        invalidEmailFormatError = false
                    )
                }
                refreshTelemetry()
            } else {
                _authState.update {
                    it.copy(
                        signedInOwnerEmail = null,
                        invalidCredentialsError = true,
                        unauthorizedEmailError = false
                    )
                }
            }
        }
    }

    fun configureInitialPassword(
        rawEmail: String,
        password: String,
        confirmPassword: String
    ) {
        val email = rawEmail.trim()
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authState.update { it.copy(invalidEmailFormatError = true) }
            return
        }
        if (!authStore.isAuthorizedEmail(email)) {
            _authState.update { it.copy(unauthorizedEmailError = true) }
            return
        }
        if (password.length < 8) {
            _authState.update { it.copy(passwordTooShortError = true) }
            return
        }
        if (password != confirmPassword) {
            _authState.update { it.copy(passwordsMismatchError = true) }
            return
        }

        val chars = password.toCharArray()
        viewModelScope.launch {
            val saved = authStore.setInitialOwnerPassword(email, chars)
            chars.fill('\u0000')
            if (saved) {
                _authState.update {
                    it.copy(
                        signedInOwnerEmail = OwnerAuthStore.AUTHORIZED_OWNER_EMAIL,
                        passwordSetupSuccessNotice = true,
                        unauthorizedEmailError = false,
                        invalidCredentialsError = false,
                        passwordTooShortError = false,
                        passwordsMismatchError = false
                    )
                }
                refreshTelemetry()
            }
        }
    }

    fun signOut() {
        _authState.update {
            it.copy(
                signedInOwnerEmail = null,
                invalidCredentialsError = false,
                unauthorizedEmailError = false
            )
        }
        _dashboardState.update { it.copy(telemetry = FacilityTelemetrySnapshot()) }
    }

    fun refreshTelemetry() {
        if (_authState.value.signedInOwnerEmail == null) return
        val current = _dashboardState.value
        _dashboardState.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            val snapshot = facilityRepo.fetchTelemetry(current.config, current.thresholds)
            _dashboardState.update {
                it.copy(telemetry = snapshot, isRefreshing = false)
            }
        }
    }

    fun saveFacilitySettings(
        newConfig: FacilityConnectionConfig,
        newThresholds: FacilityThresholds
    ): Boolean {
        if (_authState.value.signedInOwnerEmail == null) return false
        if (!facilityRepo.isValidHttpUrl(newConfig.telemetryUrl) ||
            !facilityRepo.isValidHttpUrl(newConfig.esp32CamUrl)
        ) {
            _dashboardState.update { it.copy(urlValidationError = true) }
            return false
        }
        _dashboardState.update { it.copy(urlValidationError = false) }
        viewModelScope.launch {
            facilityRepo.saveConnectionConfig(newConfig)
            facilityRepo.saveThresholds(newThresholds)
            val snapshot = facilityRepo.fetchTelemetry(newConfig, newThresholds)
            _dashboardState.update { it.copy(telemetry = snapshot) }
        }
        return true
    }

    fun saveFloorplanUri(uri: String) {
        if (_authState.value.signedInOwnerEmail == null) return
        viewModelScope.launch {
            facilityRepo.saveFloorplanUri(uri)
        }
    }
}
