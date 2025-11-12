package com.ptv.ihealth.ui

import com.ptv.ihealth.ui.screen.login.LoginScreen
import HomeScreen
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.ptv.ihealth.ui.screen.auth.AuthProgressScreen
import com.ptv.ihealth.ui.screen.auth.AuthUiState
import com.ptv.ihealth.ui.screen.auth.AuthViewModel
import com.ptv.ihealth.ui.screen.login.ErrorScreen
import com.ptv.ihealth.ui.screen.healthdata.HealthDataScreen
import com.ptv.ihealth.ui.dialog.HealthKitNotEnabledDialog
import com.ptv.ihealth.ui.menu.LeftMenuDrawer
import com.ptv.ihealth.ui.screen.healthdata.HealthDataViewModel
import com.ptv.ihealth.utils.openHuaweiHealthApp
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel,
    healthDataViewModel: HealthDataViewModel,
    onStartSignIn: () -> Unit,
    onStartHealthAuth: () -> Unit,
) {
    val authUiState by authViewModel.uiState.collectAsState()
    val healthDataState by healthDataViewModel.healthDataState.collectAsState()
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val context = LocalContext.current

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            val name = (authUiState as? AuthUiState.SignedIn)?.displayName ?: "User"
            LeftMenuDrawer(
                displayName = name,
                onSignOutClick = { authViewModel.signOut() },
                onCancelHealthAuthClick = { authViewModel.cancelHealthAuthorization(context) }
            )
        }
    ) {
        when (authUiState) {
            AuthUiState.Idle, AuthUiState.SignedOut -> {
                LoginScreen(onSignIn = {onStartSignIn()})
            }
            AuthUiState.SigningIn -> AuthProgressScreen()
            is AuthUiState.SignedIn -> {
                HomeScreen(
                    onOpenMenu = { scope.launch { drawerState.open() } },
                    onAuthorize = { onStartHealthAuth()},
                    cancelAuthorization = { authViewModel.cancelHealthAuthorization(context) }
                )
            }
            AuthUiState.NeedAuthorization -> {
                HomeScreen(
                    onOpenMenu = { scope.launch { drawerState.open() } },
                    onAuthorize = { onStartHealthAuth() },
                    cancelAuthorization = { authViewModel.cancelHealthAuthorization(context) }
                )
            }
            AuthUiState.Authorized -> HealthDataScreen(
                healthDataState = healthDataState,
                onRefresh = { healthDataViewModel.fetchHealthData() },
                onOpenMenu = { scope.launch { drawerState.open() } }
            )
            AuthUiState.HealthKitNotEnabled -> {
                HealthKitNotEnabledDialog(
                    onDismiss = { authViewModel.returnToSignedIn() },
                    onOpenHealthApp = { openHuaweiHealthApp(context) }
                )
            }
            is AuthUiState.Error -> ErrorScreen(
                message = (authUiState as AuthUiState.Error).message,
                onRetry = { authViewModel.trySilentSignIn() }
            )
        }
    }
}
