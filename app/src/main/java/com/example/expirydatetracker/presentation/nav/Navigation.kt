package com.example.expirydatetracker.presentation.nav

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.expirydatetracker.R
import com.example.expirydatetracker.presentation.screens.HistoryScreen
import com.example.expirydatetracker.presentation.screens.MainScreen
import com.example.expirydatetracker.presentation.screens.ProductScreen
import com.example.expirydatetracker.presentation.screens.ScanScreen
import com.example.expirydatetracker.presentation.viewmodel.ProductViewModel

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val viewModel: ProductViewModel = hiltViewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in listOf(Routes.MAIN, Routes.HISTORY)

    val navigateToProduct = { mode: String, productId: Long?, barcode: String? ->
        navController.navigate(Routes.product(mode, productId, barcode))
    }

    var isFabExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(currentRoute) {
        isFabExpanded = false
    }

    Scaffold(
        bottomBar = {
            if(showBottomBar) {
                Box {
                    Surface(
                        color = NavigationBarDefaults.containerColor,
                        tonalElevation = NavigationBarDefaults.Elevation
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NavBarItem(
                                icon = Icons.Default.Home,
                                label = stringResource(R.string.tab_products),
                                selected = currentRoute == Routes.MAIN,
                                onClick = {
                                    navController.navigate(Routes.MAIN) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )

                            // Spacer for center FAB
                            Box(modifier = Modifier.size(64.dp))

                            NavBarItem(
                                icon = Icons.Outlined.History,
                                label = stringResource(R.string.tab_history),
                                selected = currentRoute == Routes.HISTORY,
                                onClick = {
                                    navController.navigate(Routes.HISTORY) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }

                    FloatingActionButton(
                        onClick = { isFabExpanded = !isFabExpanded },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-28).dp)
                            .size(64.dp),
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary,
                        elevation = FloatingActionButtonDefaults.elevation(
                            defaultElevation = 6.dp
                        )
                    ) {
                        Icon(
                            if(isFabExpanded) Icons.Default.KeyboardArrowDown
                            else Icons.Default.KeyboardArrowUp,
                            contentDescription = stringResource(R.string.cd_scan),
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box {
            val padding = if(showBottomBar) {
                paddingValues
            } else {
                PaddingValues()
            }
            NavHost(
                navController = navController,
                startDestination = Routes.MAIN,
                modifier = Modifier
                    .padding(padding)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (isFabExpanded) isFabExpanded = false
                    }
            ) {
                composable(Routes.MAIN) {
                    MainScreen(
                        viewModel = viewModel,
                        onProductClick = { productId ->
                            navigateToProduct("edit", productId, null)
                        }
                    )
                }

                composable(Routes.HISTORY) {
                    HistoryScreen(viewModel = viewModel)
                }

                composable(
                    route = Routes.SCAN,
                    arguments = listOf(
                        navArgument("target") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val target = backStackEntry.arguments?.getString("target") ?: "barcode"
                    ScanScreen(
                        target = target,
                        onBack = navController::popBackStack,
                        onNavigateToProduct = navigateToProduct,
                        viewModel = viewModel
                    )
                }

                composable(
                    route = Routes.PRODUCT,
                    arguments = listOf(
                        navArgument("mode") { type = NavType.StringType },
                        navArgument("productId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("barcode") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val mode = backStackEntry.arguments?.getString("mode") ?: "add"
                    val productId = backStackEntry.arguments?.getString("productId")?.toLongOrNull()
                    val barcode = backStackEntry.arguments?.getString("barcode")

                    ProductScreen(
                        mode = mode,
                        productId = productId,
                        barcode = barcode,
                        viewModel = viewModel,
                        onBack = navController::popBackStack,
                        onScanDate = { navController.navigate(Routes.scan("date")) }
                    )
                }
            }

            AnimatedVisibility(
                visible = isFabExpanded,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-120).dp),
                enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
            ) {
                FabMenu(
                    onAddByHand = {
                        isFabExpanded = false
                        navigateToProduct("add", null, null)
                    },
                    onAddByScan = {
                        isFabExpanded = false
                        navController.navigate(Routes.scan("barcode"))
                    }
                )
            }
        }
    }
}

@Composable
private fun NavBarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = if(selected)
        MaterialTheme.colorScheme.primary
    else
        MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = color)
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

@Composable
fun FabMenu(onAddByHand: () -> Unit, onAddByScan: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SmallFabItem(
            label = stringResource(R.string.btn_add),
            onClick = onAddByHand,
            imageVector = Icons.Default.Add
        )

        SmallFabItem(
            label = stringResource(R.string.btn_scan),
            onClick = onAddByScan,
            imageVector = Icons.Default.QrCodeScanner
        )
    }
}

@Composable
fun SmallFabItem(
    label: String,
    onClick: () -> Unit,
    imageVector: ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(8.dp)
            .width(80.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        Icon(
            imageVector = imageVector,
            contentDescription = label
        )
    }
}
