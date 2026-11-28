package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.localization.AppLanguage
import com.example.model.PortalSection
import com.example.ui.DispacitoViewModel
import com.example.ui.FacilityViewModel
import com.example.ui.FirefighterViewModel
import com.example.ui.components.DispacitoTopBar
import com.example.ui.screens.AlertDetailScreen
import com.example.ui.screens.CitizenScreen
import com.example.ui.screens.CompaniesLoginScreen
import com.example.ui.screens.FacilityDashboardScreen
import com.example.ui.screens.FirefightersDashboardScreen
import com.example.ui.screens.FirefightersLoginScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NewsDetailScreen
import com.example.ui.screens.RiskMapScreen
import com.example.ui.theme.DispacitoTheme

const val ROUTE_HOME = "home"
const val ROUTE_CITIZEN = "citizen"
const val ROUTE_NEWS_DETAIL = "news_detail"
const val ROUTE_ALERT_DETAIL = "alert_detail"
const val ROUTE_RISK_MAP = "risk_map"
const val ROUTE_COMPANIES_PORTAL = "companies_portal"
const val ROUTE_FIREFIGHTERS_LOGIN = "firefighters_login"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DispacitoApp()
        }
    }
}

@Composable
fun DispacitoApp(
    viewModel: DispacitoViewModel = viewModel(),
    facilityViewModel: FacilityViewModel = viewModel(),
    firefighterViewModel: FirefighterViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ownerAuth by facilityViewModel.authState.collectAsStateWithLifecycle()
    val facilityState by facilityViewModel.dashboardState.collectAsStateWithLifecycle()
    val ffAuth by firefighterViewModel.authState.collectAsStateWithLifecycle()
    val ffPortal by firefighterViewModel.portalState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    val layoutDirection = if (state.language == AppLanguage.AR) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        DispacitoTheme(isArabic = state.language == AppLanguage.AR) {
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    DispacitoTopBar(
                        lang = state.language,
                        showBack = currentRoute != ROUTE_HOME,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = { viewModel.toggleLanguage() }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                lang = state.language,
                                onSelectSection = { section ->
                                    when (section) {
                                        PortalSection.CITIZEN -> navController.navigate(ROUTE_CITIZEN)
                                        PortalSection.COMPANIES -> navController.navigate(ROUTE_COMPANIES_PORTAL)
                                        PortalSection.FIREFIGHTERS -> navController.navigate(ROUTE_FIREFIGHTERS_LOGIN)
                                    }
                                }
                            )
                        }

                        composable(ROUTE_CITIZEN) {
                            CitizenScreen(
                                state = state,
                                onSelectGovernorate = { viewModel.selectGovernorate(it) },
                                onAreaTextChange = { viewModel.updateSelectedArea(it) },
                                onApplyAreaFilter = { viewModel.applyAreaAndRefreshNews() },
                                onRefreshAlerts = { viewModel.refreshAlerts() },
                                onRefreshNews = { viewModel.refreshNews() },
                                onRefreshWeather = { viewModel.refreshWeather() },
                                onOpenAlertDetail = { alert ->
                                    viewModel.selectAlert(alert)
                                    navController.navigate(ROUTE_ALERT_DETAIL)
                                },
                                onOpenNewsDetail = { item ->
                                    viewModel.selectNewsItem(item)
                                    navController.navigate(ROUTE_NEWS_DETAIL)
                                },
                                onOpenRiskMap = {
                                    navController.navigate(ROUTE_RISK_MAP)
                                },
                                onLocationPermissionResult = { viewModel.onLocationPermissionResult(it) },
                                onNotificationPermissionResult = { viewModel.onNotificationPermissionResult(it) },
                                onToggleSoundVibration = { viewModel.setUrgentSoundVibrationEnabled(it) }
                            )
                        }

                        composable(ROUTE_NEWS_DETAIL) {
                            NewsDetailScreen(
                                lang = state.language,
                                newsItem = state.selectedNewsItem
                            )
                        }

                        composable(ROUTE_ALERT_DETAIL) {
                            AlertDetailScreen(
                                lang = state.language,
                                alert = state.selectedAlert,
                                onOpenRiskMap = { navController.navigate(ROUTE_RISK_MAP) }
                            )
                        }

                        composable(ROUTE_RISK_MAP) {
                            RiskMapScreen(
                                state = state,
                                onLocationPermissionResult = { viewModel.onLocationPermissionResult(it) },
                                onSetLocationSharing = { viewModel.setLocationSharingEnabled(it) },
                                onSelectGovernorate = { viewModel.selectGovernorate(it) },
                                onSetRadiusKm = { viewModel.setMapRadiusKm(it) },
                                onOpenAlertDetail = { alert ->
                                    viewModel.selectAlert(alert)
                                    navController.navigate(ROUTE_ALERT_DETAIL)
                                }
                            )
                        }

                        composable(ROUTE_COMPANIES_PORTAL) {
                            val signedInOwner = ownerAuth.signedInOwnerEmail
                            if (signedInOwner == null) {
                                CompaniesLoginScreen(
                                    lang = state.language,
                                    authState = ownerAuth,
                                    onSignIn = { email, pw -> facilityViewModel.signIn(email, pw) },
                                    onConfigureInitialPassword = { email, pw, confirm ->
                                        facilityViewModel.configureInitialPassword(email, pw, confirm)
                                    },
                                    onClearErrors = { facilityViewModel.clearAuthErrors() }
                                )
                            } else {
                                FacilityDashboardScreen(
                                    lang = state.language,
                                    ownerEmail = signedInOwner,
                                    uiState = facilityState,
                                    onRefresh = { facilityViewModel.refreshTelemetry() },
                                    onSaveSettings = { cfg, th ->
                                        facilityViewModel.saveFacilitySettings(cfg, th)
                                    },
                                    onSaveFloorplanUri = { uri ->
                                        facilityViewModel.saveFloorplanUri(uri)
                                    },
                                    onSignOut = { facilityViewModel.signOut() }
                                )
                            }
                        }

                        composable(ROUTE_FIREFIGHTERS_LOGIN) {
                            if (ffAuth.signedInEmail == null) {
                                FirefightersLoginScreen(
                                    lang = state.language,
                                    authState = ffAuth,
                                    onSignIn = { email -> firefighterViewModel.attemptSignIn(email) },
                                    onClearFeedback = { firefighterViewModel.clearAuthFeedback() },
                                    onAddAllowlistEmail = { email, role ->
                                        firefighterViewModel.addAllowlistEmail(email, role)
                                    },
                                    onRemoveAllowlistEmail = { email ->
                                        firefighterViewModel.removeAllowlistEmail(email)
                                    }
                                )
                            } else {
                                FirefightersDashboardScreen(
                                    lang = state.language,
                                    authState = ffAuth,
                                    portalState = ffPortal,
                                    onSelectFirefighter = { email ->
                                        firefighterViewModel.selectTeamFirefighter(email)
                                    },
                                    onSaveProfile = { profile ->
                                        firefighterViewModel.saveProfile(profile)
                                    },
                                    onSaveProfilePhoto = { uri ->
                                        firefighterViewModel.saveProfilePhoto(uri)
                                    },
                                    onSaveConnectionAndThresholds = { cfg, th ->
                                        firefighterViewModel.saveConnectionAndThresholds(cfg, th)
                                    },
                                    onClearUrlError = { firefighterViewModel.clearUrlError() },
                                    onRefresh = { firefighterViewModel.refreshTelemetry() },
                                    onSignOut = { firefighterViewModel.signOut() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
