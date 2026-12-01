package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A refund issued to a student — increases their outstanding balance (money handed back
 *  out), tracked separately from reversals (which undo a payment that never should have
 *  counted in the first place). */
@Entity(
    tableName = "refunds",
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
data class Refund(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val amountPaise: Long,
    val reason: String,
    val dateEpochDay: Long,
    val createdByUserId: Long
)
