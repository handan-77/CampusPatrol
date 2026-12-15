package com.campus.patrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.campus.patrol.ui.navigation.CampusPatrolNavHost
import com.campus.patrol.ui.theme.CampusPatrolTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * 应用唯一入口。Manifest 已声明此类。
 * 界面全部交给 Compose：主题 + 八页导航，页面文件在 ui/ 目录下。
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusPatrolTheme {
                CampusPatrolNavHost()
            }
        }
    }
}
