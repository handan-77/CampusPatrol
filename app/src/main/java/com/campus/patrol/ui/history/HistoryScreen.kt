package com.campus.patrol.ui.history

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.runtime.Composable
import com.campus.patrol.ui.components.PatrolScaffold
import com.campus.patrol.ui.components.PlaceholderBody

/** 巡检历史页（下一步实现记录列表 + 下拉刷新，点击进入详情） */
@Composable
fun HistoryScreen(onBack: () -> Unit, onOpenDetail: (Long) -> Unit = {}) {
    PatrolScaffold(title = "巡检历史", onBack = onBack) {
        PlaceholderBody(
            title = "巡检历史",
            description = "按时间倒序展示所有巡检记录，点击任意一条可查看记录详情与现场照片。页面正在开发中。",
            icon = Icons.Outlined.History,
        )
    }
}
