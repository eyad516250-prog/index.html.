package com.example.ui

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.util.Patterns
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AllowlistStore
import com.example.data.DispacitoRepository
import com.example.data.EgyptData
import com.example.localization.AppLanguage
import com.example.model.AlertsLoadState
import com.example.model.EgyptGovernorate
import com.example.model.LockedSectionAuthState
import com.example.model.NewsItem
import com.example.model.NewsLoadState
import com.example.model.OfficialAlert
import com.example.model.PortalSection
import com.example.model.UserLocationState
import com.example.model.WeatherLoadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DispacitoUiState(
    val language: AppLanguage = AppLanguage.AR,
    val selectedGovernorate: EgyptGovernorate = EgyptGovernorate.CAIRO,
    val selectedArea: String = "",
    val mapRadiusKm: Int = 50,
    val alertsState: AlertsLoadState = AlertsLoadState.Loading,
    val newsState: NewsLoadState = NewsLoadState.Loading,
    val weatherState: WeatherLoadState = WeatherLoadState.Loading,
    val lastAlertsSuccessAt: String? = null,
    val lastNewsSuccessAt: String? = null,
    val lastWeatherSuccessAt: String? = null,
    val selectedNewsItem: NewsItem? = null,
    val selectedAlert: OfficialAlert? = null,
    val userLocation: UserLocationState = UserLocationState(),
    val locationUnavailableNotice: Boolean = false,
    val urgentAlertSoundVibrationEnabled: Boolean = false,
    val notificationPermissionGranted: Boolean = false,
    val companiesAuth: LockedSectionAuthState = LockedSectionAuthState(),
    val firefightersAuth: LockedSectionAuthState = LockedSectionAuthState()
) {
    fun referenceCoordinates(): Pair<Double, Double> {
        val useUser = userLocation.permissionGranted &&
            userLocation.sharingEnabled &&
            userLocation.latitude != null &&
            userLocation.longitude != null &&
            EgyptData.isInsideEgyptBounds(userLocation.latitude, userLocation.longitude)
        return if (useUser) {
            userLocation.latitude!! to userLocation.longitude!!
        } else {
            selectedGovernorate.lat to selectedGovernorate.lon
        }
    }

    fun activeAlertsInRange(): List<OfficialAlert> {
        val loaded = (alertsState as? AlertsLoadState.Success)?.alerts ?: return emptyList()
        if (mapRadiusKm >= 500) return loaded
        val (refLat, refLon) = referenceCoordinates()
        return loaded.filter { alert ->
            EgyptData.distanceKm(refLat, refLon, alert.lat, alert.lon) <= mapRadiusKm.toDouble()
        }
    }
}

class DispacitoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DispacitoRepository()
    private val allowlistStore = AllowlistStore(application.applicationContext)

    private val _uiState = MutableStateFlow(DispacitoUiState())
    val uiState: StateFlow<DispacitoUiState> = _uiState.asStateFlow()

    init {
        refreshPermissionsSnapshot()
        observeAllowlists()
        refreshAllFeeds()
    }

    private fun observeAllowlists() {
        viewModelScope.launch {
            allowlistStore.observeAllowlist(PortalSection.COMPANIES).collect { list ->
                _uiState.update { state ->
                    state.copy(companiesAuth = state.companiesAuth.copy(allowlist = list))
                }
            }
        }
        viewModelScope.launch {
            allowlistStore.observeAllowlist(PortalSection.FIREFIGHTERS).collect { list ->
                _uiState.update { state ->
                    state.copy(firefightersAuth = state.firefightersAuth.copy(allowlist = list))
                }
            }
        }
    }

    fun refreshPermissionsSnapshot() {
        val ctx = getApplication<Application>().applicationContext
        val coarseGranted = ContextCompat.checkSelfPermission(
            ctx,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                ctx,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        _uiState.update { state ->
            state.copy(
                userLocation = state.userLocation.copy(permissionGranted = coarseGranted),
                notificationPermissionGranted = notifGranted
            )
        }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
        _uiState.update { it.copy(language = next) }
        refreshAllFeeds()
    }

    fun selectGovernorate(gov: EgyptGovernorate) {
        _uiState.update { it.copy(selectedGovernorate = gov) }
        refreshNews()
        refreshWeather()
    }

    fun updateSelectedArea(area: String) {
        _uiState.update { it.copy(selectedArea = area) }
    }

    fun applyAreaAndRefreshNews() {
        refreshNews()
    }

    fun setMapRadiusKm(radiusKm: Int) {
        _uiState.update { it.copy(mapRadiusKm = radiusKm) }
    }

    fun refreshAllFeeds() {
        refreshAlerts()
        refreshNews()
        refreshWeather()
    }

    fun refreshAlerts() {
        val state = _uiState.value
        _uiState.update { it.copy(alertsState = AlertsLoadState.Loading) }
        viewModelScope.launch {
            val result = repository.fetchEgyptOfficialAlerts(
                lang = state.language,
                lastSuccessAt = state.lastAlertsSuccessAt
            )
            _uiState.update { current ->
                val newSuccessAt = (result as? AlertsLoadState.Success)?.lastSuccessAt
                    ?: current.lastAlertsSuccessAt
                current.copy(alertsState = result, lastAlertsSuccessAt = newSuccessAt)
            }
        }
    }

    fun refreshNews() {
        val state = _uiState.value
        _uiState.update { it.copy(newsState = NewsLoadState.Loading) }
        viewModelScope.launch {
            val result = repository.fetchEgyptFireNews(
                lang = state.language,
                governorate = state.selectedGovernorate,
                areaFilter = state.selectedArea,
                lastSuccessAt = state.lastNewsSuccessAt
            )
            _uiState.update { current ->
                val newSuccessAt = (result as? NewsLoadState.Success)?.lastSuccessAt
                    ?: current.lastNewsSuccessAt
                current.copy(newsState = result, lastNewsSuccessAt = newSuccessAt)
            }
        }
    }

    fun refreshWeather() {
        val state = _uiState.value
        val (lat, lon) = state.referenceCoordinates()
        val usingUserLoc = state.userLocation.permissionGranted &&
            state.userLocation.sharingEnabled &&
            state.userLocation.latitude != null &&
            state.userLocation.longitude != null &&
            EgyptData.isInsideEgyptBounds(state.userLocation.latitude, state.userLocation.longitude)

        val areaAr = if (usingUserLoc) {
            "موقعك الحالي (${state.selectedGovernorate.nameAr})"
        } else if (state.selectedArea.isNotBlank()) {
            "${state.selectedGovernorate.nameAr} — ${state.selectedArea.trim()}"
        } else {
            state.selectedGovernorate.nameAr
        }
        val areaEn = if (usingUserLoc) {
            "Your Location (${state.selectedGovernorate.nameEn})"
        } else if (state.selectedArea.isNotBlank()) {
            "${state.selectedGovernorate.nameEn} — ${state.selectedArea.trim()}"
        } else {
            state.selectedGovernorate.nameEn
        }

        _uiState.update { it.copy(weatherState = WeatherLoadState.Loading) }
        viewModelScope.launch {
            val result = repository.fetchWeather48h(
                lang = state.language,
                lat = lat,
                lon = lon,
                areaLabelAr = areaAr,
                areaLabelEn = areaEn,
                lastSuccessAt = state.lastWeatherSuccessAt
            )
            _uiState.update { current ->
                val newSuccessAt = (result as? WeatherLoadState.Success)?.forecast?.lastUpdated
                    ?: current.lastWeatherSuccessAt
                current.copy(weatherState = result, lastWeatherSuccessAt = newSuccessAt)
            }
        }
    }

    fun selectNewsItem(item: NewsItem) {
        _uiState.update { it.copy(selectedNewsItem = item) }
    }

    fun selectAlert(alert: OfficialAlert) {
        _uiState.update { it.copy(selectedAlert = alert) }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        _uiState.update { state ->
            state.copy(
                userLocation = state.userLocation.copy(
                    permissionGranted = granted,
                    sharingEnabled = granted
                ),
                locationUnavailableNotice = !granted
            )
        }
        if (granted) {
            fetchApproximateLocation()
        }
    }

    fun setLocationSharingEnabled(enabled: Boolean) {
        if (!enabled) {
            _uiState.update { state ->
                state.copy(
                    userLocation = state.userLocation.copy(
                        sharingEnabled = false,
                        latitude = null,
                        longitude = null,
                        updatedAt = null
                    ),
                    locationUnavailableNotice = false
                )
            }
            refreshWeather()
        } else if (_uiState.value.userLocation.permissionGranted) {
            _uiState.update { state ->
                state.copy(userLocation = state.userLocation.copy(sharingEnabled = true))
            }
            fetchApproximateLocation()
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchApproximateLocation() {
        val ctx = getApplication<Application>().applicationContext
        val granted = ContextCompat.checkSelfPermission(
            ctx,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            _uiState.update { it.copy(locationUnavailableNotice = true) }
            return
        }

        val locationManager = ctx.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var bestLocation: Location? = null
        if (locationManager != null) {
            for (provider in providers) {
                val loc = runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
                if (loc != null && (bestLocation == null || loc.time > bestLocation.time)) {
                    bestLocation = loc
                }
            }
        }

        if (bestLocation != null) {
            applyResolvedLocation(bestLocation)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && locationManager != null) {
            val provider = when {
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                else -> null
            }
            if (provider != null) {
                runCatching {
                    locationManager.getCurrentLocation(
                        provider,
                        null,
                        ContextCompat.getMainExecutor(ctx)
                    ) { loc ->
                        if (loc != null) {
                            applyResolvedLocation(loc)
                        } else {
                            _uiState.update { it.copy(locationUnavailableNotice = true) }
                        }
                    }
                }.onFailure {
                    _uiState.update { it.copy(locationUnavailableNotice = true) }
                }
            } else {
                _uiState.update { it.copy(locationUnavailableNotice = true) }
            }
        } else {
            _uiState.update { it.copy(locationUnavailableNotice = true) }
        }
    }

    private fun applyResolvedLocation(location: Location) {
        val fmt = SimpleDateFormat("HH:mm", Locale.ENGLISH)
        val timeStr = fmt.format(Date())
        val lat = location.latitude
        val lon = location.longitude
        val nearestGov = if (EgyptData.isInsideEgyptBounds(lat, lon)) {
            EgyptData.nearestGovernorate(lat, lon)
        } else {
            _uiState.value.selectedGovernorate
        }

        _uiState.update { state ->
            state.copy(
                selectedGovernorate = nearestGov,
                locationUnavailableNotice = false,
                userLocation = state.userLocation.copy(
                    permissionGranted = true,
                    sharingEnabled = true,
                    latitude = lat,
                    longitude = lon,
                    updatedAt = timeStr
                )
            )
        }
        refreshNews()
        refreshWeather()
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        _uiState.update { state ->
            state.copy(
                notificationPermissionGranted = granted,
                urgentAlertSoundVibrationEnabled = if (granted) true else state.urgentAlertSoundVibrationEnabled
            )
        }
    }

    fun setUrgentSoundVibrationEnabled(enabled: Boolean) {
        _uiState.update { it.copy(urgentAlertSoundVibrationEnabled = enabled) }
    }

    fun attemptLockedSignIn(section: PortalSection, rawEmail: String) {
        val email = rawEmail.trim().lowercase()
        val isValidFormat = email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
        if (!isValidFormat) {
            updateAuthState(section) {
                it.copy(invalidEmailFormat = true, accessDeniedMessage = false)
            }
            return
        }

        val currentAuth = authStateFor(section)
        if (currentAuth.allowlist.contains(email)) {
            updateAuthState(section) {
                it.copy(
                    signedInEmail = email,
                    accessDeniedMessage = false,
                    invalidEmailFormat = false
                )
            }
        } else {
            updateAuthState(section) {
                it.copy(
                    signedInEmail = null,
                    accessDeniedMessage = true,
                    invalidEmailFormat = false
                )
            }
        }
    }

    fun signOutLockedSection(section: PortalSection) {
        updateAuthState(section) {
            it.copy(signedInEmail = null, accessDeniedMessage = false, invalidEmailFormat = false)
        }
    }

    fun clearAuthFeedback(section: PortalSection) {
        updateAuthState(section) {
            it.copy(accessDeniedMessage = false, invalidEmailFormat = false)
        }
    }

    fun addAllowlistEmail(section: PortalSection, rawEmail: String): Boolean {
        val email = rawEmail.trim().lowercase()
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) return false
        viewModelScope.launch {
            allowlistStore.addEmail(section, email)
        }
        return true
    }

    fun removeAllowlistEmail(section: PortalSection, email: String) {
        viewModelScope.launch {
            allowlistStore.removeEmail(section, email)
            val auth = authStateFor(section)
            if (auth.signedInEmail == email) {
                signOutLockedSection(section)
            }
        }
    }

    private fun authStateFor(section: PortalSection): LockedSectionAuthState =
        when (section) {
            PortalSection.COMPANIES -> _uiState.value.companiesAuth
            PortalSection.FIREFIGHTERS -> _uiState.value.firefightersAuth
            PortalSection.CITIZEN -> LockedSectionAuthState()
        }

    private fun updateAuthState(
        section: PortalSection,
        transform: (LockedSectionAuthState) -> LockedSectionAuthState
    ) {
        _uiState.update { state ->
            when (section) {
                PortalSection.COMPANIES -> state.copy(companiesAuth = transform(state.companiesAuth))
                PortalSection.FIREFIGHTERS -> state.copy(firefightersAuth = transform(state.firefightersAuth))
                PortalSection.CITIZEN -> state
            }
        }
    }
}
