package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.academy.manager.data.entity.FeeTemplate
import kotlinx.coroutines.flow.Flow

@Dao
interface FeeTemplateDao {
    @Insert
    suspend fun insert(template: FeeTemplate): Long

    @Insert
    suspend fun insertAll(templates: List<FeeTemplate>)

    @Query("SELECT * FROM fee_templates ORDER BY course ASC")
    fun observeAll(): Flow<List<FeeTemplate>>

    @Query("SELECT * FROM fee_templates WHERE course = :course LIMIT 1")
    suspend fun getByCourse(course: String): FeeTemplate?
}
