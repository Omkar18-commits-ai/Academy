package com.academy.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.academy.manager.data.entity.PromiseToPay
import kotlinx.coroutines.flow.Flow

@Dao
interface PromiseToPayDao {
    @Insert
    suspend fun insert(promise: PromiseToPay): Long

    @Update
    suspend fun update(promise: PromiseToPay)

    @Query("SELECT * FROM promise_to_pay WHERE studentId = :studentId ORDER BY promisedDateEpochDay DESC")
    fun observeForStudent(studentId: Long): Flow<List<PromiseToPay>>

    @Query("SELECT * FROM promise_to_pay WHERE resolved = 0 ORDER BY promisedDateEpochDay ASC")
    fun observeAllOpen(): Flow<List<PromiseToPay>>
}
