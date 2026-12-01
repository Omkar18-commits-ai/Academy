package com.academy.manager.data.repository

import com.academy.manager.data.db.AppDatabase
import com.academy.manager.data.entity.PromiseToPay
import com.academy.manager.util.DateUtil
import kotlinx.coroutines.flow.Flow

class PromiseRepository(private val db: AppDatabase) {

    fun observeAllOpen(): Flow<List<PromiseToPay>> = db.promiseToPayDao().observeAllOpen()

    fun observeForStudent(studentId: Long): Flow<List<PromiseToPay>> = db.promiseToPayDao().observeForStudent(studentId)

    suspend fun addPromise(studentId: Long, note: String, promisedDateEpochDay: Long, userId: Long) {
        db.promiseToPayDao().insert(
            PromiseToPay(
                studentId = studentId,
                note = note,
                promisedDateEpochDay = promisedDateEpochDay,
                createdOnEpochDay = DateUtil.today(),
                createdByUserId = userId
            )
        )
    }

    suspend fun markResolved(promise: PromiseToPay) {
        db.promiseToPayDao().update(promise.copy(resolved = true))
    }
}
