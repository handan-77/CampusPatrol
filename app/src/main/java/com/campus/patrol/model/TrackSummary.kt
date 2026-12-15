package com.campus.patrol.model

/**
 * 一条已保存轨迹的摘要，由 Room 聚合查询直接映射（不是 @Entity，也不建表）。
 * 供「已保存轨迹」列表 / 回看页使用：按 trackId 分组，取起止时间与点数。
 *
 * 字段名必须与 TrackDao.tracks() 查询结果的列名一致，Room 才能完成映射。
 */
data class TrackSummary(
    val trackId: Long,
    val startTime: Long,
    val endTime: Long,
    val pointCount: Int,
) {
    /** 轨迹时长（毫秒），UI 可自行格式化为 mm:ss */
    val durationMs: Long get() = (endTime - startTime).coerceAtLeast(0L)
}
