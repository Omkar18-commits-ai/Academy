package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.academy.manager.data.entity.PaymentAllocation
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentAllocationDao {
    @Insert
    suspend fun insert(allocation: PaymentAllocation): Long

    @Insert
    suspend fun insertAll(allocations: List<PaymentAllocation>): List<Long>

    @Query("SELECT * FROM payment_allocations WHERE paymentId = :paymentId")
    suspend fun getForPayment(paymentId: Long): List<PaymentAllocation>

    @Query("SELECT * FROM payment_allocations WHERE chargeId = :chargeId")
    suspend fun getForCharge(chargeId: Long): List<PaymentAllocation>

    @Query("SELECT * FROM payment_allocations WHERE chargeId = :chargeId")
    fun observeForCharge(chargeId: Long): Flow<List<PaymentAllocation>>

    @Query("SELECT * FROM payment_allocations")
    suspend fun getAll(): List<PaymentAllocation>
}
