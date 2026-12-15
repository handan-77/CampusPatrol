package com.campus.patrol.ui.components

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA)

/** 统一的记录时间显示格式 */
fun formatDateTime(millis: Long): String = dateTimeFormat.format(Date(millis))
