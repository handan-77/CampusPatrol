package com.campus.patrol.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** 设备状态配色：正常为绿，其余（如维修）为橙色提醒 */
private val StatusOkColor = Color(0xFF1B5E20)
private val StatusOkBg = Color(0xFFC8E6C9)
private val StatusWarnColor = Color(0xFF8D5A00)
private val StatusWarnBg = Color(0xFFFFE0B2)

/** 设备状态标签：查询页与巡检表单页共用 */
@Composable
fun StatusChip(text: String, ok: Boolean) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (ok) StatusOkBg else StatusWarnBg,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (ok) StatusOkColor else StatusWarnColor,
        )
    }
}
