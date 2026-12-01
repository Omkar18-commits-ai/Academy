package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Marks a [Payment] as voided. The payment row itself is never deleted — a reversal is an
 *  additional row that, once present for a given paymentId, causes every allocation of that
 *  payment to be excluded from the outstanding-balance calculation. */
@Entity(
    tableName = "reversals",
    foreignKeys = [
        ForeignKey(
            entity = Payment::class,
            parentColumns = ["id"],
            childColumns = ["paymentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("paymentId", unique = true)]
)
data class Reversal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val paymentId: Long,
    val reason: String,
    val dateEpochDay: Long,
    val createdByUserId: Long
)
