package com.campus.patrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.campus.patrol.data.local.UserPrefs
import com.campus.patrol.ui.navigation.CampusPatrolNavHost
import com.campus.patrol.ui.theme.CampusPatrolTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 应用唯一入口。Manifest 已声明此类。
 * 界面全部交给 Compose：主题（读取本机偏好）+ 八页导航，页面文件在 ui/ 目录下。
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var userPrefs: UserPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 顶栏是“师大红”，状态栏一律使用浅色图标；导航栏跟随浅色 / 深色主题。
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )
        setContent {
            val themeMode by userPrefs.themeMode.collectAsStateWithLifecycle(initialValue = "system")
            CampusPatrolTheme(themeMode = themeMode) {
                CampusPatrolNavHost()
            }
        }
    }
}
