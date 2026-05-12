package com.kashtakala.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import android.net.Uri
import androidx.navigation.compose.*
import com.kashtakala.app.data.AuthState
import com.kashtakala.app.data.KashtaKalaViewModel
import com.kashtakala.app.ui.screens.*

sealed class Screen(val route: String, val icon: ImageVector, val label: String) {
    object Catalog   : Screen("catalog",   Icons.Default.Menu,          "Catalog")
    object Estimator : Screen("estimator", Icons.Default.Calculate,      "Estimator")
    object History   : Screen("history",   Icons.Default.History,        "History")
    object Portfolio : Screen("portfolio", Icons.Default.PhotoLibrary,   "Portfolio")
    object Find      : Screen("find",      Icons.Default.LocationOn,      "Find")
    object AiSuggest : Screen("ai_suggest",Icons.Default.AutoAwesome,    "AI Advisor")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KashtaKalaApp(geminiApiKey: String) {
    val viewModel: KashtaKalaViewModel = viewModel()
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    when (authState) {
        is AuthState.LoggedOut -> {
            AuthScreen(viewModel = viewModel)
        }
        is AuthState.LoggedIn -> {
            val user = (authState as AuthState.LoggedIn).user
            MainApp(geminiApiKey = geminiApiKey, viewModel = viewModel, userName = user.fullName)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainApp(
    geminiApiKey: String,
    viewModel: KashtaKalaViewModel,
    userName: String
) {
    val navController = rememberNavController()
    var showProfileMenu by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // AI Advisor removed from bottom bar — now in top-right area
                val items = listOf(
                    Screen.Catalog,
                    Screen.Estimator,
                    Screen.History,
                    Screen.Portfolio,
                    Screen.Find
                )
                items.forEach { screen ->
                    NavigationBarItem(
                        icon  = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.label) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        // Profile button overlay
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(
                navController    = navController,
                startDestination = Screen.Catalog.route
            ) {
                composable(Screen.Catalog.route)   { CatalogScreen(viewModel = viewModel, navController = navController) }
                composable(Screen.Estimator.route) { EstimatorScreen(navController) }
                composable(Screen.History.route)   { HistoryScreen(viewModel = viewModel) }
                composable(Screen.Portfolio.route) { PortfolioScreen(viewModel = viewModel) }
                composable(Screen.Find.route)      { CarpentersScreen(viewModel = viewModel) }
                composable(Screen.AiSuggest.route) { AiSuggestScreen(geminiApiKey) }

                composable("design_detail/{designId}") { backStackEntry ->
                    val designId = backStackEntry.arguments?.getString("designId") ?: ""
                    DesignDetailScreen(
                        designId = designId,
                        viewModel = viewModel,
                        navController = navController
                    )
                }

                composable("portfolio_detail/{itemId}") { backStackEntry ->
                    val itemId = backStackEntry.arguments?.getString("itemId")?.toIntOrNull() ?: 0
                    PortfolioDetailScreen(
                        itemId = itemId,
                        viewModel = viewModel,
                        navController = navController
                    )
                }

                composable("quote_result/{customer}/{material}/{labor}/{total}/{wood}/{dims}") { backStackEntry ->
                    val args     = backStackEntry.arguments!!
                    val customer = Uri.decode(args.getString("customer") ?: "")
                    val material = args.getString("material")?.toDoubleOrNull() ?: 0.0
                    val labor    = args.getString("labor")?.toDoubleOrNull()    ?: 0.0
                    val total    = args.getString("total")?.toDoubleOrNull()    ?: 0.0
                    val wood     = Uri.decode(args.getString("wood") ?: "")
                    val dims     = Uri.decode(args.getString("dims") ?: "")
                    QuoteResultScreen(customer, material, labor, total, wood, dims, navController, viewModel)
                }
            }

            // Top-right area: AI Advisor + Profile buttons
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // AI Advisor button
                FilledTonalIconButton(
                    onClick = {
                        navController.navigate(Screen.AiSuggest.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Advisor", modifier = Modifier.size(22.dp))
                }

                // Profile button
                Box {
                    FilledTonalIconButton(
                        onClick = { showProfileMenu = true },
                        modifier = Modifier.size(40.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Profile", modifier = Modifier.size(22.dp))
                    }

                    DropdownMenu(
                        expanded = showProfileMenu,
                        onDismissRequest = { showProfileMenu = false }
                    ) {
                        // User info header
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text(
                                userName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Logged in",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF4CAF50)
                            )
                        }
                        Divider()
                        DropdownMenuItem(
                            text = { Text("Logout", color = MaterialTheme.colorScheme.error) },
                            onClick = {
                                showProfileMenu = false
                                viewModel.logout()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                        )
                    }
                }
            }
        }
    }
}
