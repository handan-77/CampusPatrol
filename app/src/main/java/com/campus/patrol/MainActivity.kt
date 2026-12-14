package com.campus.patrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint

/**
 * 应用唯一入口。Manifest 已声明此类。
 * 说明：本文件只提供最小可运行壳，保证工程能编译安装；
 *       申倩接入导航时，把 setContent 里的内容替换为 CampusPatrolNavHost() 即可。
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Text(text = "校园设备巡检 · 工程骨架已就绪")
                }
            }
        }
    }
}
