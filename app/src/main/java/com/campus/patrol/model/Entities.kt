package com.campus.patrol.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Relation

/** 巡检记录主表 */
@Entity(tableName = "records")
data class InspectionRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: String,
    val deviceName: String,
    val room: String,
    val address: String,
    val inspector: String,
    val note: String,
    val createdAt: Long = System.currentTimeMillis(),
)

/** 照片表：外键级联删除，path 存 App 内部文件绝对路径 */
@Entity(
    tableName = "photos",
    foreignKeys = [ForeignKey(
        entity = InspectionRecord::class,
        parentColumns = ["id"],
        childColumns = ["recordId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [androidx.room.Index("recordId")],
)
data class Photo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recordId: Long,
    val path: String,
)

/** 轨迹点表 */
@Entity(tableName = "track_points", indices = [androidx.room.Index("trackId")])
data class TrackPoint(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackId: Long,
    val lat: Double,
    val lng: Double,
    val timestamp: Long,
)

/** 记录 + 照片的一对多组合，详情页按 ID 读取用 */
data class RecordWithPhotos(
    @Embedded val record: InspectionRecord,
    @Relation(parentColumn = "id", entityColumn = "recordId") val photos: List<Photo>,
)
