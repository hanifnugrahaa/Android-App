package com.hanifnugraha.smartremoteac.ui.navigation


import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hanifnugraha.smartremoteac.ui.screens.adddevice.AddDeviceScreen
import com.hanifnugraha.smartremoteac.ui.screens.remote.RemoteScreen
import com.hanifnugraha.smartremoteac.ui.screens.remotetest.RemoteTestScreen
import com.hanifnugraha.smartremoteac.ui.screens.scandevice.ScanDeviceScreen
import com.hanifnugraha.smartremoteac.ui.screens.selectac.SelectAcScreen
import com.hanifnugraha.smartremoteac.ui.screens.selectdevice.SelectDeviceScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "add_device",
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -fullWidth },
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -fullWidth },
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(300)
            )
        }
    ) {

        composable(route = "remote/{brandName}",
            arguments = listOf(navArgument("brandName") {
                type = NavType.StringType }))
        {
            RemoteScreen(navController = navController)
        }
        composable("select_ac") {
            SelectAcScreen(navController = navController)
        }
        composable("add_device") {
            AddDeviceScreen(navController = navController)
        }
        composable("scan_device") {
            ScanDeviceScreen(navController = navController)
        }
        composable("select_device") {
            SelectDeviceScreen(navController = navController)
        }
        composable(
            route = "remote_test/{brandName}",
            arguments = listOf(navArgument("brandName") { type = NavType.StringType })
        ) {
            RemoteTestScreen(navController = navController)
        }

    }
}
