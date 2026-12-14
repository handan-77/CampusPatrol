package com.campus.patrol.data.repository

import com.campus.patrol.data.local.RecordDao
import com.campus.patrol.model.InspectionRecord
import com.campus.patrol.model.Photo
import com.campus.patrol.model.RecordWithPhotos
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InspectionRepository @Inject constructor(private val dao: RecordDao) {
    fun allRecords(): Flow<List<InspectionRecord>> = dao.all()

    suspend fun detail(id: Long): RecordWithPhotos? = dao.byId(id)

    suspend fun save(record: InspectionRecord, photos: List<Photo>) {
        dao.insert(record, photos)
    }

    suspend fun delete(id: Long) = dao.deleteById(id)
}
