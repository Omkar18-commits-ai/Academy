package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A note+date logged by Front Desk / Accounts recording that a student has promised to pay
 *  by a given date. Shows up on the Due / Follow-up list until it is marked resolved. */
@Entity(
    tableName = "promise_to_pay",
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId")]
)
data class PromiseToPay(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val note: String,
    val promisedDateEpochDay: Long,
    val createdOnEpochDay: Long,
    val createdByUserId: Long,
    val resolved: Boolean = false
)
