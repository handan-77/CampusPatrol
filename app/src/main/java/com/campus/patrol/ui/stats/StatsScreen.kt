package com.campus.patrol.ui.stats

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.runtime.Composable
import com.campus.patrol.ui.components.PatrolScaffold
import com.campus.patrol.ui.components.PlaceholderBody

/** 筛选统计页（下一步实现按教室/日期筛选，统计巡检数量与完成情况） */
@Composable
fun StatsScreen(onBack: () -> Unit) {
    PatrolScaffold(title = "筛选统计", onBack = onBack) {
        PlaceholderBody(
            title = "筛选统计",
            description = "按教室、日期范围筛选巡检记录，展示巡检数量、覆盖设备等统计结果。页面正在开发中。",
            icon = Icons.Outlined.Insights,
        )
    }
}
