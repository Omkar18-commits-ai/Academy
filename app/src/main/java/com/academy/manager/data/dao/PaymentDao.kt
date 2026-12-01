package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.academy.manager.data.entity.Payment
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Insert
    suspend fun insert(payment: Payment): Long

    @Insert
    suspend fun insertAll(payments: List<Payment>): List<Long>

    @Query("SELECT * FROM payments WHERE studentId = :studentId ORDER BY dateEpochDay DESC, id DESC")
    fun observeForStudent(studentId: Long): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE id = :id")
    suspend fun getById(id: Long): Payment?

    @Query("SELECT * FROM payments ORDER BY dateEpochDay DESC")
    suspend fun getAll(): List<Payment>

    @Query("SELECT * FROM payments ORDER BY dateEpochDay DESC")
    fun observeAll(): Flow<List<Payment>>
}
