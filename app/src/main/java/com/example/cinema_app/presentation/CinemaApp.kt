package com.example.cinema_app.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cinema_app.R
import com.example.cinema_app.domain.model.AuthState
import com.example.cinema_app.domain.model.User
import com.example.cinema_app.presentation.auth.AuthViewModel
import com.example.cinema_app.presentation.navigation.CinemaNavHost
import com.example.cinema_app.presentation.navigation.TopLevelDestination
import com.example.cinema_app.presentation.navigation.navigateToTopLevel
import com.example.cinema_app.presentation.navigation.topLevelRoutes
import com.example.cinema_app.presentation.theme.CinemaGradients
import com.example.cinema_app.presentation.theme.SurfaceElevated
import com.example.cinema_app.presentation.theme.TextMuted

/**
 * Entry point. The app opens straight on the афиша (as a guest) — login is never
 * forced. Authentication happens on demand from gated actions (билеты, профиль,
 * booking, the avatar) which navigate to the [Routes.AUTH] screen.
 */
@Composable
fun CinemaApp() {
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
    val authState by authViewModel.authState.collectAsStateWithLifecycle()

    when (val state = authState) {
        AuthState.Loading -> SplashScreen()
        else -> MainApp(currentUser = (state as? AuthState.Authenticated)?.user)
    }
}

@Composable
private fun MainApp(currentUser: User?) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in topLevelRoutes

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                CinemaBottomBar(
                    currentRoute = currentRoute,
                    onSelect = { destination -> navController.navigateToTopLevel(destination.route) },
                )
            }
        },
    ) { innerPadding ->
        CinemaNavHost(
            navController = navController,
            currentUser = currentUser,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        )
    }
}

@Composable
private fun SplashScreen() {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(76.dp).clip(RoundedCornerShape(22.dp)).background(CinemaGradients.brand),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_cinepass_logo),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(44.dp),
            )
        }
    }
}

@Composable
private fun CinemaBottomBar(
    currentRoute: String?,
    onSelect: (TopLevelDestination) -> Unit,
) {
    NavigationBar(
        containerColor = SurfaceElevated,
        tonalElevation = 0.dp,
    ) {
        TopLevelDestination.entries.forEach { destination ->
            val selected = currentRoute == destination.route
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(destination) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.icon,
                        contentDescription = destination.label,
                    )
                },
                label = { Text(destination.label, style = MaterialTheme.typography.labelMedium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted,
                ),
            )
        }
    }
}
