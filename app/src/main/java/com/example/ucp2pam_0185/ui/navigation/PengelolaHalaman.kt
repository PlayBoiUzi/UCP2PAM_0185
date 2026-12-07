package com.example.ucp2pam_0185.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam_0185.ui.screen.auth.LoginScreen
import com.example.ucp2pam_0185.ui.screen.auth.RegisterScreen
import com.example.ucp2pam_0185.ui.screen.hewan.HewanDetailScreen
import com.example.ucp2pam_0185.ui.screen.hewan.HewanFormScreen
import com.example.ucp2pam_0185.ui.screen.hewan.HomeScreen
import com.example.ucp2pam_0185.ui.viewmodel.AppViewModelProvider
import com.example.ucp2pam_0185.ui.viewmodel.AuthViewModel
import com.example.ucp2pam_0185.ui.viewmodel.HewanDetailViewModel
import com.example.ucp2pam_0185.ui.viewmodel.HewanFormViewModel
import com.example.ucp2pam_0185.ui.viewmodel.HewanListViewModel

@Composable
fun PengelolaHalaman(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    if (authState.isCheckingSession) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Memeriksa sesi keamanan JWT...",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        return
    }

    val isAuthenticated = authState.session != null
    val startRoute = if (isAuthenticated) DestinasiHome.route else DestinasiLogin.route

    // Global Auth Guard: redirect immediately when session changes (login / logout / 401-403 token expiry)
    LaunchedEffect(isAuthenticated) {
        val currentRoute = navController.currentDestination?.route
        if (!isAuthenticated && currentRoute != null &&
            currentRoute != DestinasiLogin.route &&
            currentRoute != DestinasiRegister.route
        ) {
            navController.navigate(DestinasiLogin.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        } else if (isAuthenticated &&
            (currentRoute == DestinasiLogin.route || currentRoute == DestinasiRegister.route)
        ) {
            navController.navigate(DestinasiHome.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startRoute,
        modifier = modifier
    ) {
        composable(route = DestinasiLogin.route) {
            LoginScreen(
                uiState = authState,
                onEmailChange = authViewModel::onLoginEmailChange,
                onPasswordChange = authViewModel::onLoginPasswordChange,
                onLoginClick = authViewModel::login,
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(route = DestinasiRegister.route) {
            RegisterScreen(
                uiState = authState,
                onUsernameChange = authViewModel::onRegUsernameChange,
                onEmailChange = authViewModel::onRegEmailChange,
                onPasswordChange = authViewModel::onRegPasswordChange,
                onConfirmPasswordChange = authViewModel::onRegConfirmPasswordChange,
                onRegisterClick = authViewModel::register,
                onNavigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = DestinasiHome.route) { backStackEntry ->
            val listViewModel: HewanListViewModel = viewModel(factory = AppViewModelProvider.Factory)
            val listState by listViewModel.uiState.collectAsStateWithLifecycle()

            val refreshTrigger by backStackEntry.savedStateHandle
                .getStateFlow("refresh_catalog", false)
                .collectAsStateWithLifecycle()

            LaunchedEffect(refreshTrigger) {
                if (refreshTrigger) {
                    listViewModel.refreshHewan()
                    backStackEntry.savedStateHandle["refresh_catalog"] = false
                }
            }

            HomeScreen(
                username = authState.session?.username.orEmpty(),
                uiState = listState,
                onSearchChange = listViewModel::onSearchQueryChange,
                onStatusFilterChange = listViewModel::onStatusFilterChange,
                onRefresh = listViewModel::refreshHewan,
                onAddHewanClick = {
                    navController.navigate(DestinasiTambah.route)
                },
                onHewanClick = { id ->
                    navController.navigate(DestinasiDetail.createRoute(id))
                },
                onEditHewanClick = { id ->
                    navController.navigate(DestinasiEdit.createRoute(id))
                },
                onDeleteHewanConfirm = listViewModel::deleteHewan,
                onLogoutConfirm = authViewModel::logout,
                onSnackbarConsumed = listViewModel::clearSnackbar
            )
        }

        composable(route = DestinasiTambah.route) {
            val formViewModel: HewanFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
            val formState by formViewModel.uiState.collectAsStateWithLifecycle()

            HewanFormScreen(
                uiState = formState,
                onNamaChange = formViewModel::onNamaChange,
                onJenisChange = formViewModel::onJenisChange,
                onTanggalLahirChange = formViewModel::onTanggalLahirChange,
                onHargaChange = formViewModel::onHargaChange,
                onStatusChange = formViewModel::onStatusChange,
                onSaveClick = formViewModel::saveHewan,
                onNavigateBack = { navController.popBackStack() },
                onSaveSuccess = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_catalog", true)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetail.HEWAN_ID_ARG) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val detailViewModel: HewanDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
            val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()

            val detailRefresh by backStackEntry.savedStateHandle
                .getStateFlow("refresh_detail", false)
                .collectAsStateWithLifecycle()

            LaunchedEffect(detailRefresh) {
                if (detailRefresh) {
                    detailViewModel.loadDetail()
                    backStackEntry.savedStateHandle["refresh_detail"] = false
                }
            }

            HewanDetailScreen(
                uiState = detailState,
                onNavigateBack = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_catalog", true)
                    navController.popBackStack()
                },
                onEditClick = { id ->
                    navController.navigate(DestinasiEdit.createRoute(id))
                },
                onToggleStatusClick = {
                    detailViewModel.toggleStatus()
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_catalog", true)
                },
                onDeleteConfirm = {
                    detailViewModel.deleteHewan(
                        onDeleted = {
                            navController.previousBackStackEntry
                                ?.savedStateHandle
                                ?.set("refresh_catalog", true)
                            navController.popBackStack()
                        }
                    )
                },
                onRetry = detailViewModel::loadDetail,
                onSnackbarConsumed = detailViewModel::clearSnackbar
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEdit.HEWAN_ID_ARG) { type = NavType.IntType }
            )
        ) {
            val formViewModel: HewanFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
            val formState by formViewModel.uiState.collectAsStateWithLifecycle()

            HewanFormScreen(
                uiState = formState,
                onNamaChange = formViewModel::onNamaChange,
                onJenisChange = formViewModel::onJenisChange,
                onTanggalLahirChange = formViewModel::onTanggalLahirChange,
                onHargaChange = formViewModel::onHargaChange,
                onStatusChange = formViewModel::onStatusChange,
                onSaveClick = formViewModel::saveHewan,
                onNavigateBack = { navController.popBackStack() },
                onSaveSuccess = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_detail", true)
                    runCatching {
                        navController.getBackStackEntry(DestinasiHome.route)
                            .savedStateHandle["refresh_catalog"] = true
                    }
                    navController.popBackStack()
                }
            )
        }
    }
}
