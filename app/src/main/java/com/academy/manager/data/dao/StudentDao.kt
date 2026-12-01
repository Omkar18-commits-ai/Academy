package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.academy.manager.data.entity.Student
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Insert
    suspend fun insert(student: Student): Long

    @Insert
    suspend fun insertAll(students: List<Student>): List<Long>

    @Update
    suspend fun update(student: Student)

    @Query("SELECT * FROM students ORDER BY name ASC")
    fun observeAll(): Flow<List<Student>>

    @Query("SELECT * FROM students ORDER BY name ASC")
    suspend fun getAllSnapshot(): List<Student>

    @Query("SELECT * FROM students WHERE id = :id")
    fun observeById(id: Long): Flow<Student?>

    @Query("SELECT * FROM students WHERE id = :id")
    suspend fun getById(id: Long): Student?

    @Query(
        """
        SELECT * FROM students
        WHERE (:query = '' OR name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%')
          AND (:batch = '' OR batch = :batch)
          AND (:status = '' OR status = :status)
        ORDER BY name ASC
        """
    )
    fun search(query: String, batch: String, status: String): Flow<List<Student>>

    @Query("SELECT DISTINCT batch FROM students ORDER BY batch ASC")
    fun observeAllBatches(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM students")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM students WHERE status = 'ACTIVE'")
    fun observeActiveCount(): Flow<Int>
}
