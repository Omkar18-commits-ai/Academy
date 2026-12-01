package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.academy.manager.data.entity.Reversal
import kotlinx.coroutines.flow.Flow

@Dao
interface ReversalDao {
    @Insert
    suspend fun insert(reversal: Reversal): Long

    @Query("SELECT * FROM reversals WHERE paymentId = :paymentId LIMIT 1")
    suspend fun getForPayment(paymentId: Long): Reversal?

    @Query("SELECT * FROM reversals")
    suspend fun getAll(): List<Reversal>

    @Query("SELECT * FROM reversals")
    fun observeAll(): Flow<List<Reversal>>
}
