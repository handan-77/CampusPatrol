package com.campus.patrol.data.repository

import com.campus.patrol.data.local.TrackDao
import com.campus.patrol.model.TrackPoint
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
}
