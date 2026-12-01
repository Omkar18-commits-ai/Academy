package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.academy.manager.data.entity.StudentService
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentServiceDao {
    @Insert
    suspend fun insert(service: StudentService): Long

    @Insert
    suspend fun insertAll(services: List<StudentService>): List<Long>

    @Update
    suspend fun update(service: StudentService)

    @Query("SELECT * FROM student_services WHERE studentId = :studentId ORDER BY startedOnEpochDay DESC")
    fun observeForStudent(studentId: Long): Flow<List<StudentService>>

    @Query("SELECT * FROM student_services WHERE studentId = :studentId")
    suspend fun getForStudent(studentId: Long): List<StudentService>
}
