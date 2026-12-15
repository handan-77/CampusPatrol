package com.campus.patrol.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import com.campus.patrol.model.InspectionRecord
import com.campus.patrol.model.Photo
import com.campus.patrol.model.RecordWithPhotos
import com.campus.patrol.model.TrackPoint
import com.campus.patrol.model.TrackSummary
import kotlinx.coroutines.flow.Flow

@Database(
    entities = [InspectionRecord::class, Photo::class, TrackPoint::class],
    version = 1,
    exportSchema = false,
)
abstract class PatrolDatabase : RoomDatabase() {
    abstract fun recordDao(): RecordDao
    abstract fun trackDao(): TrackDao
}

@Dao
interface RecordDao {
    @Query("SELECT * FROM records ORDER BY createdAt DESC")
    fun all(): Flow<List<InspectionRecord>>

    @Transaction
    @Query("SELECT * FROM records WHERE id = :id")
    suspend fun byId(id: Long): RecordWithPhotos?

    @Transaction
    suspend fun insert(record: InspectionRecord, photos: List<Photo>) {
        val id = insertRecord(record)
        photos.forEach { insertPhoto(it.copy(recordId = id)) }
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: InspectionRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: Photo)

    @Query("DELETE FROM records WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface TrackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoints(points: List<TrackPoint>)

    @Query("SELECT * FROM track_points WHERE trackId = :trackId ORDER BY timestamp ASC")
    suspend fun points(trackId: Long): List<TrackPoint>

    @Query("SELECT * FROM track_points WHERE trackId = :trackId ORDER BY timestamp ASC")
    fun pointsFlow(trackId: Long): Flow<List<TrackPoint>>

    /**
     * 列出所有已保存轨迹：按 trackId 聚合，最近开始的排最前。
     * 返回 Flow —— 保存新轨迹或删除轨迹后，列表会自动刷新。
     */
    @Query(
        "SELECT trackId, MIN(timestamp) AS startTime, MAX(timestamp) AS endTime, " +
            "COUNT(*) AS pointCount FROM track_points GROUP BY trackId ORDER BY startTime DESC"
    )
    fun tracks(): Flow<List<TrackSummary>>

    /** 一次性列表快照：进入回看页、导出列表时用 */
    @Query(
        "SELECT trackId, MIN(timestamp) AS startTime, MAX(timestamp) AS endTime, " +
            "COUNT(*) AS pointCount FROM track_points GROUP BY trackId ORDER BY startTime DESC"
    )
    suspend fun tracksOnce(): List<TrackSummary>

    @Query("DELETE FROM track_points WHERE trackId = :trackId")
    suspend fun clearTrack(trackId: Long)
}
