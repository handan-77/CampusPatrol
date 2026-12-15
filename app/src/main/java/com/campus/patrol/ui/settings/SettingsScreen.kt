package com.campus.patrol.ui.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import com.campus.patrol.ui.components.PatrolScaffold
import com.campus.patrol.ui.components.PlaceholderBody

/** 设置页（下一步实现巡检人姓名设置、主题切换） */
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    PatrolScaffold(title = "设置", onBack = onBack) {
        PlaceholderBody(
            title = "设置",
            description = "设置巡检人姓名（保存巡检记录时自动填写）、切换浅色 / 深色 / 跟随系统主题。页面正在开发中。",
            icon = Icons.Outlined.Settings,
        )
    }
}
