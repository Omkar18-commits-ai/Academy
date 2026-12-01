package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.academy.manager.data.entity.Charge
import kotlinx.coroutines.flow.Flow

@Dao
interface ChargeDao {
    @Insert
    suspend fun insert(charge: Charge): Long

    @Insert
    suspend fun insertAll(charges: List<Charge>): List<Long>

    @Query("SELECT * FROM charges WHERE studentId = :studentId ORDER BY dueDateEpochDay ASC")
    fun observeForStudent(studentId: Long): Flow<List<Charge>>

    @Query("SELECT * FROM charges WHERE studentId = :studentId ORDER BY dueDateEpochDay ASC")
    suspend fun getForStudent(studentId: Long): List<Charge>

    @Query("SELECT * FROM charges")
    suspend fun getAll(): List<Charge>

    @Query("SELECT * FROM charges WHERE id = :id")
    suspend fun getById(id: Long): Charge?
}
