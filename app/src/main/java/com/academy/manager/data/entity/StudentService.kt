package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** An add-on service (Food / Hostel / Transport) a student has opted into. Each one
 *  generates its own [Charge] rows, separate from the fee-plan instalments. */
@Entity(
    tableName = "student_services",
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
data class StudentService(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val type: ServiceType,
    val monthlyAmountPaise: Long,
    val startedOnEpochDay: Long,
    val active: Boolean = true
)
