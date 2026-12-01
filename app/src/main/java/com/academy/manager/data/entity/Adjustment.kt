package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A discount or other credit adjustment applied against a student's outstanding balance
 *  (not tied to any one charge — it reduces the overall balance owed). */
@Entity(
    tableName = "adjustments",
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
data class Adjustment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val amountPaise: Long,
    val reason: String,
    val dateEpochDay: Long,
    val createdByUserId: Long
)
