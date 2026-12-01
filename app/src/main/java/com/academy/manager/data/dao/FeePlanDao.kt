package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.academy.manager.data.entity.FeePlan
import kotlinx.coroutines.flow.Flow

@Dao
interface FeePlanDao {
    @Insert
    suspend fun insert(plan: FeePlan): Long

    @Query("SELECT * FROM fee_plans WHERE studentId = :studentId ORDER BY createdOnEpochDay DESC")
    fun observeForStudent(studentId: Long): Flow<List<FeePlan>>

    @Query("SELECT * FROM fee_plans WHERE studentId = :studentId ORDER BY createdOnEpochDay DESC LIMIT 1")
    suspend fun getLatestForStudent(studentId: Long): FeePlan?
}
