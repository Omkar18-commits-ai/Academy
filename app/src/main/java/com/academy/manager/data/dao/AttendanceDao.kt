package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.academy.manager.data.entity.AttendanceRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: AttendanceRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<AttendanceRecord>)

    @Query("SELECT * FROM attendance_records WHERE batch = :batch AND dateEpochDay = :dateEpochDay")
    fun observeForBatchAndDate(batch: String, dateEpochDay: Long): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE studentId = :studentId ORDER BY dateEpochDay DESC")
    fun observeForStudent(studentId: Long): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE studentId = :studentId AND dateEpochDay BETWEEN :fromDay AND :toDay ORDER BY dateEpochDay ASC")
    suspend fun getForStudentRange(studentId: Long, fromDay: Long, toDay: Long): List<AttendanceRecord>

    @Query("SELECT * FROM attendance_records WHERE dateEpochDay = :dateEpochDay")
    suspend fun getForDate(dateEpochDay: Long): List<AttendanceRecord>

    @Query("SELECT * FROM attendance_records")
    suspend fun getAll(): List<AttendanceRecord>
}
