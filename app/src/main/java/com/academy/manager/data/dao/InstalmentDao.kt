package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.academy.manager.data.entity.Instalment
import kotlinx.coroutines.flow.Flow

@Dao
interface InstalmentDao {
    @Insert
    suspend fun insert(instalment: Instalment): Long

    @Insert
    suspend fun insertAll(instalments: List<Instalment>): List<Long>

    @Query("SELECT * FROM instalments WHERE feePlanId = :feePlanId ORDER BY sequence ASC")
    fun observeForPlan(feePlanId: Long): Flow<List<Instalment>>

    @Query("SELECT * FROM instalments WHERE feePlanId = :feePlanId ORDER BY sequence ASC")
    suspend fun getForPlan(feePlanId: Long): List<Instalment>

    @Query("SELECT * FROM instalments WHERE id = :id")
    suspend fun getById(id: Long): Instalment?
}
