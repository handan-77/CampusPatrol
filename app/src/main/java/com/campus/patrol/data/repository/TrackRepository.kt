package com.campus.patrol.data.repository

import com.campus.patrol.data.local.TrackDao
import com.campus.patrol.model.TrackPoint
import com.campus.patrol.model.TrackSummary
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrackRepository @Inject constructor(private val dao: TrackDao) {
    suspend fun save(points: List<TrackPoint>) {
        if (points.isEmpty()) return
        val trackId = points.first().trackId
        dao.clearTrack(trackId)
        dao.insertPoints(points)
    }

    suspend fun points(trackId: Long): List<TrackPoint> = dao.points(trackId)

    fun pointsFlow(trackId: Long): Flow<List<TrackPoint>> = dao.pointsFlow(trackId)

    /** 列出已保存轨迹（Flow，数据库变化时列表自动刷新）——回看页入口 */
    fun savedTracks(): Flow<List<TrackSummary>> = dao.tracks()

    /** 一次性列表快照 */
    suspend fun savedTracksOnce(): List<TrackSummary> = dao.tracksOnce()

    /** 删除某条已保存轨迹 */
    suspend fun deleteTrack(trackId: Long) = dao.clearTrack(trackId)
}
