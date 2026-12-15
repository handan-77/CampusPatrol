package com.campus.patrol.ui.detail

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.runtime.Composable
import com.campus.patrol.ui.components.PatrolScaffold
import com.campus.patrol.ui.components.PlaceholderBody

/** 记录详情页（下一步按记录 ID 读取：设备、巡检人、备注、时间、照片） */
@Composable
fun DetailScreen(onBack: () -> Unit) {
    PatrolScaffold(title = "记录详情", onBack = onBack) {
        PlaceholderBody(
            title = "记录详情",
            description = "展示单条巡检记录的完整信息：设备、位置、巡检人、备注、时间以及最多 3 张现场照片。页面正在开发中。",
            icon = Icons.Outlined.Description,
        )
    }
}
