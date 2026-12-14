package com.campus.patrol.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.campus.patrol.model.TrackPoint
import java.io.File

/** 轨迹导出 CSV 到 App 外部 files 目录并触发分享（扩展项②） */
object CsvExporter {
    /** 纯函数：把轨迹点序列化为 CSV 文本，便于单元测试（不涉及 Android 环境） */
    fun buildCsv(points: List<TrackPoint>): String {
        val sb = StringBuilder("timestamp,lat,lng\n")
        points.forEach { sb.append(it.timestamp).append(',').append(it.lat).append(',').append(it.lng).append('\n') }
        return sb.toString()
    }

    fun export(context: Context, points: List<TrackPoint>): Uri? {
        if (points.isEmpty()) return null
        val dir = File(context.getExternalFilesDir(null), "exports").apply { mkdirs() }
        val file = File(dir, "track_${System.currentTimeMillis()}.csv")
        file.writeText(buildCsv(points), Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(share, "导出轨迹 CSV"))
        return uri
    }
}
