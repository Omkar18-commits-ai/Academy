package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.academy.manager.data.entity.Adjustment
import kotlinx.coroutines.flow.Flow

@Dao
interface AdjustmentDao {
    @Insert
    suspend fun insert(adjustment: Adjustment): Long

    @Query("SELECT * FROM adjustments WHERE studentId = :studentId ORDER BY dateEpochDay DESC")
    fun observeForStudent(studentId: Long): Flow<List<Adjustment>>

    @Query("SELECT * FROM adjustments")
    suspend fun getAll(): List<Adjustment>
}
