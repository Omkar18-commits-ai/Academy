package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A payment received from a student. May be partially or fully allocated to one or more
 *  charges via [PaymentAllocation] rows. A payment is never deleted — if it needs to be
 *  undone, a [Reversal] row is written against it instead, preserving the audit trail. */
@Entity(
    tableName = "payments",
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
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val amountPaise: Long,
    val dateEpochDay: Long,
    val mode: PaymentMode,
    val recordedByUserId: Long,
    val recordedByRole: UserRole,
    val note: String = ""
)
