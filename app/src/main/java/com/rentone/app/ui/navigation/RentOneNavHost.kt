package com.rentone.app.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rentone.app.ui.screens.BiometricLockScreen
import com.rentone.app.ui.screens.DashboardScreen
import com.rentone.app.ui.screens.FinancesScreen
import com.rentone.app.ui.screens.OnboardingScreen
import com.rentone.app.ui.screens.PaywallScreen
import com.rentone.app.ui.screens.PropertiesTenantsScreen
import com.rentone.app.ui.screens.PropertyDetailScreen
import com.rentone.app.ui.screens.RemindersScreen
import com.rentone.app.ui.screens.SettingsScreen
import com.rentone.app.ui.screens.SplashScreen
import com.rentone.app.ui.screens.TenantsScreen
import com.rentone.app.ui.viewmodel.RentOneViewModel

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val mainTabRoutes = setOf(
    Routes.DASHBOARD,
    Routes.ASSETS,
    Routes.FINANCES,
    Routes.SETTINGS
)

@Composable
fun RentOneNavHost(
    viewModel: RentOneViewModel,
    activity: FragmentActivity
) {
    val state by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }
    LaunchedEffect(state.infoMessage) {
        state.infoMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearInfo()
        }
    }

    if (state.needsBiometricUnlock) {
        BiometricLockScreen(
            state = state,
            onUnlock = { viewModel.promptBiometricUnlock(activity) }
        )
        return
    }

    val startDestination = when {
        !state.onboardingCompleted -> Routes.SPLASH
        else -> Routes.MAIN
    }

    Box(Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = startDestination) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Routes.ONBOARDING) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    viewModel = viewModel,
                    activity = activity,
                    onComplete = {
                        navController.navigate(Routes.MAIN) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.MAIN) {
                MainScaffold(
                    viewModel = viewModel,
                    activity = activity,
                    snackbarHostState = snackbarHostState,
                    onNavigatePremium = { navController.navigate(Routes.PREMIUM) },
                    onLogout = {
                        viewModel.logout()
                        navController.navigate(Routes.ONBOARDING) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Routes.PREMIUM,
                enterTransition = { fadeIn(tween(250)) },
                exitTransition = { fadeOut(tween(250)) },
                popEnterTransition = { fadeIn(tween(250)) },
                popExitTransition = { fadeOut(tween(250)) }
            ) {
                PaywallScreen(
                    currentPlan = state.subscriptionPlan,
                    onSelectPlan = { plan -> viewModel.purchasePlan(activity, plan) },
                    onDismiss = { navController.popBackStack() }
                )
            }
        }

        if (state.showPaywall) {
            PaywallScreen(
                currentPlan = state.subscriptionPlan,
                onSelectPlan = { plan -> viewModel.purchasePlan(activity, plan) },
                onDismiss = { viewModel.dismissPaywall() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScaffold(
    viewModel: RentOneViewModel,
    activity: FragmentActivity,
    snackbarHostState: SnackbarHostState,
    onNavigatePremium: () -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.DASHBOARD
    val showBottomBar = currentRoute in mainTabRoutes

    val items = listOf(
        BottomNavItem(Routes.DASHBOARD, state.strings.dashboard, Icons.Default.Dashboard),
        BottomNavItem(Routes.ASSETS, "Biens", Icons.Default.Home),
        BottomNavItem(Routes.FINANCES, state.strings.financesTab, Icons.Default.AccountBalance),
        BottomNavItem(Routes.SETTINGS, state.strings.settings, Icons.Default.Settings),
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = com.rentone.app.ui.theme.Background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    items.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                                unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    state = state,
                    onMarkPaid = viewModel::markPaymentPaid,
                    onShareWhatsApp = viewModel::shareReceiptViaWhatsApp,
                    onDismissReceipt = viewModel::clearLastReceipt,
                    onNavigateReminders = { navController.navigate(Routes.REMINDERS) },
                    onNavigateAssets = {
                        navController.navigate(Routes.ASSETS) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateTenants = { navController.navigate(Routes.TENANTS) },
                    onNavigateFinances = {
                        navController.navigate(Routes.FINANCES) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(Routes.ASSETS) {
                PropertiesTenantsScreen(
                    state = state,
                    onAddProperty = viewModel::addProperty,
                    onDeleteProperty = viewModel::deleteProperty,
                    onAddTenant = viewModel::addTenant,
                    onRequestAddProperty = viewModel::requestAddProperty,
                    onPropertyClick = { propertyId ->
                        navController.navigate(Routes.propertyDetail(propertyId))
                    },
                    onNavigateTenants = { navController.navigate(Routes.TENANTS) }
                )
            }
            composable(Routes.FINANCES) {
                FinancesScreen(
                    state = state,
                    onScanInvoice = viewModel::scanInvoice,
                    onExportFiscal = viewModel::exportFiscalReport
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    state = state,
                    onLanguageChange = viewModel::setLanguage,
                    onCurrencyChange = viewModel::setCurrency,
                    onDarkModeChange = viewModel::setDarkMode,
                    onBankDetailsChange = viewModel::setBankDetails,
                    onSignatureChange = viewModel::setReceiptSignature,
                    onUserNameChange = viewModel::setUserName,
                    onUserEmailChange = viewModel::setUserEmail,
                    onUpgrade = onNavigatePremium,
                    onNavigateReminders = { navController.navigate(Routes.REMINDERS) },
                    onLogout = onLogout,
                    onShowInfo = viewModel::showInfo
                )
            }
            composable(
                route = Routes.REMINDERS,
                enterTransition = { slideInFromEnd() },
                exitTransition = { slideOutToStart() },
                popEnterTransition = { slideInFromStart() },
                popExitTransition = { slideOutToEnd() }
            ) {
                RemindersScreen(
                    state = state,
                    onToggle = viewModel::toggleReminder,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Routes.TENANTS,
                enterTransition = { slideInFromEnd() },
                exitTransition = { slideOutToStart() },
                popEnterTransition = { slideInFromStart() },
                popExitTransition = { slideOutToEnd() }
            ) {
                TenantsScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onAddTenant = viewModel::addTenant
                )
            }
            composable(
                route = Routes.PROPERTY_DETAIL,
                arguments = listOf(navArgument("propertyId") { type = NavType.StringType }),
                enterTransition = { slideInFromEnd() },
                exitTransition = { slideOutToStart() },
                popEnterTransition = { slideInFromStart() },
                popExitTransition = { slideOutToEnd() }
            ) { backStackEntry ->
                val propertyId = backStackEntry.arguments?.getString("propertyId") ?: return@composable
                PropertyDetailScreen(
                    propertyId = propertyId,
                    state = state,
                    onBack = { navController.popBackStack() },
                    onRenewLease = viewModel::renewLease,
                    onTerminateLease = viewModel::terminateLease
                )
            }
        }
    }
}
