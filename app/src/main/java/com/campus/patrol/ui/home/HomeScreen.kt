package com.campus.patrol.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.campus.patrol.R
import com.campus.patrol.ui.components.PatrolScaffold
import com.campus.patrol.ui.components.SchoolBadge
import com.campus.patrol.ui.navigation.Routes
import com.campus.patrol.ui.settings.SettingsViewModel

/** 首页功能入口 */
private data class HomeEntry(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String,
)

private val entries = listOf(
    HomeEntry("设备查询", "按教室查设备", Icons.Outlined.Search, Routes.QUERY),
    // 表单必须针对某一台设备填写，所以入口先进入设备查询页，选中设备后再进入表单。
    HomeEntry("巡检表单", "选设备后填写并拍照", Icons.Outlined.PhotoCamera, Routes.QUERY_PICK),
    HomeEntry("巡检历史", "全部巡检记录", Icons.Outlined.History, Routes.HISTORY),
    HomeEntry("记录详情", "最近一条记录与照片", Icons.Outlined.Description, Routes.detail(0)),
    HomeEntry("巡检轨迹", "路线与点位地图", Icons.Outlined.Route, Routes.TRACK),
    HomeEntry("筛选统计", "按条件汇总", Icons.Outlined.Insights, Routes.STATS),
)

private val settingsEntry = HomeEntry("设置", "主题与巡检人", Icons.Outlined.Settings, Routes.SETTINGS)

/**
 * 首页：校徽欢迎卡片 + 功能宫格 + 学校落款。所有页面都从这里进入。
 * 欢迎语读取设置页保存的巡检人姓名，未填写时显示“巡检员”。
 */
@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val inspector by viewModel.inspector.collectAsStateWithLifecycle()
    val schoolName = stringResource(R.string.school_name)
    PatrolScaffold(title = "校园设备巡检", subtitle = schoolName) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(2) }) {
                WelcomeCard(
                    inspector = inspector,
                    onStart = { onNavigate(Routes.QUERY) },
                )
            }
            item(span = { GridItemSpan(2) }) {
                Text(
                    text = "功能入口",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                )
            }
            items(entries) { entry ->
                EntryCard(entry = entry, onClick = { onNavigate(entry.route) })
            }
            item(span = { GridItemSpan(2) }) {
                WideEntryCard(entry = settingsEntry, onClick = { onNavigate(settingsEntry.route) })
            }
            item(span = { GridItemSpan(2) }) {
                SchoolFooter()
            }
        }
    }
}

/**
 * 欢迎卡片：“师大红”渐变底 + 校徽 + 个性化问候 + 校训 + 开始按钮。
 * 右下角放一枚淡化的校徽水印，增加校园辨识度。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WelcomeCard(inspector: String, onStart: () -> Unit) {
    val name = inspector.ifBlank { "巡检员" }
    Card(
        onClick = onStart,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFC8181C), Color(0xFF980E13)),
                    ),
                ),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_school_badge),
                contentDescription = null,
                alpha = 0.12f,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 48.dp, y = 40.dp)
                    .size(220.dp),
            )
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SchoolBadge(size = 76.dp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "你好，$name",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "先查询教室设备，再填写巡检表单并拍照留存。",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color(0xFFFFDEA6).copy(alpha = 0.7f)),
                        ) {
                            Text(
                                text = stringResource(R.string.school_motto),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFFFE6B0),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        // 按钮文字用深红，浅色与深色主题下都保持清晰对比。
                        contentColor = Color(0xFF980E13),
                    ),
                ) {
                    Text(
                        text = "开始一次巡检",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

/** 功能入口卡片：图标放在浅红色圆底上，白色卡片配一圈极淡的红色描边。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryCard(entry: HomeEntry, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            IconBubble(entry.icon)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = entry.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** 通栏入口卡片（设置）：左侧图标，中间文字，右侧箭头，和上方宫格区分开。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WideEntryCard(entry: HomeEntry, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBubble(entry.icon)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = entry.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun IconBubble(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** 页面底部的学校落款 */
@Composable
private fun SchoolFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SchoolBadge(size = 30.dp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${stringResource(R.string.school_name)} · 校园设备巡检",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
