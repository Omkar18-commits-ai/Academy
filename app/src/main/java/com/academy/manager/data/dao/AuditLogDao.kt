package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.academy.manager.data.entity.AuditLog
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditLogDao {
    @Insert
    suspend fun insert(log: AuditLog): Long

    @Insert
    suspend fun insertAll(logs: List<AuditLog>)

    @Query("SELECT * FROM audit_logs WHERE studentId = :studentId ORDER BY timestampEpochMillis DESC")
    fun observeForStudent(studentId: Long): Flow<List<AuditLog>>

    @Query("SELECT * FROM audit_logs ORDER BY timestampEpochMillis DESC LIMIT 200")
    fun observeRecent(): Flow<List<AuditLog>>
}
