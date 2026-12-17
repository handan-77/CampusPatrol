package com.campus.patrol.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.campus.patrol.R

/**
 * 校徽：放在白色圆形底上，保证在“师大红”顶栏、卡片等任何背景上都清晰完整。
 * [size] 为整体尺寸，校徽本身会在白色圆底内留出一圈边距。
 */
@Composable
fun SchoolBadge(size: Dp = 32.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_school_badge),
            contentDescription = "湖南师范大学校徽",
            modifier = Modifier
                .size(size)
                .padding(size * 0.09f),
        )
    }
}
