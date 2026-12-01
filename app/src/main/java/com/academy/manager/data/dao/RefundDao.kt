package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.academy.manager.data.entity.Refund
import kotlinx.coroutines.flow.Flow

@Dao
interface RefundDao {
    @Insert
    suspend fun insert(refund: Refund): Long

    @Query("SELECT * FROM refunds WHERE studentId = :studentId ORDER BY dateEpochDay DESC")
    fun observeForStudent(studentId: Long): Flow<List<Refund>>

    @Query("SELECT * FROM refunds")
    suspend fun getAll(): List<Refund>
}
