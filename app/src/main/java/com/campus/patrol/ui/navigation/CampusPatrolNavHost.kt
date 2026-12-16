package com.campus.patrol.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.campus.patrol.ui.detail.DetailScreen
import com.campus.patrol.ui.form.FormScreen
import com.campus.patrol.ui.history.HistoryScreen
import com.campus.patrol.ui.home.HomeScreen
import com.campus.patrol.ui.query.QueryScreen
import com.campus.patrol.ui.settings.SettingsScreen
import com.campus.patrol.ui.stats.StatsScreen
import com.campus.patrol.ui.track.TrackScreen

/**
 * 应用导航图：首页 + 七个二级页面，共八页。
 * 页面之间只传 ID 参数，具体数据由各自的 ViewModel 从仓库读取。
 */
@Composable
fun CampusPatrolNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier,
    ) {
        composable(Routes.HOME) {
            HomeScreen(onNavigate = { navController.navigate(it) })
        }
        composable(Routes.QUERY) {
            QueryScreen(
                onBack = { navController.navigateUp() },
                onOpenForm = { navController.navigate(Routes.form(it)) },
            )
        }
        composable(Routes.QUERY_PICK) {
            QueryScreen(
                onBack = { navController.navigateUp() },
                onOpenForm = { navController.navigate(Routes.form(it)) },
                pickForForm = true,
            )
        }
        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument("deviceId") { type = NavType.StringType }),
        ) {
            FormScreen(
                onBack = { navController.navigateUp() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(
                onBack = { navController.navigateUp() },
                onOpenDetail = { navController.navigate(Routes.detail(it)) },
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) {
            DetailScreen(
                onBack = { navController.navigateUp() },
                onOpenDetail = { navController.navigate(Routes.detail(it)) },
            )
        }
        composable(Routes.TRACK) {
            TrackScreen(onBack = { navController.navigateUp() })
        }
        composable(Routes.STATS) {
            StatsScreen(onBack = { navController.navigateUp() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.navigateUp() })
        }
    }
}
