package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A single debit on a student's ledger — either an instalment coming due, or a service
 *  add-on charge. The ledger balance is always derived by summing charges minus payments
 *  minus adjustments; nothing is ever cached. */
@Entity(
    tableName = "charges",
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("instalmentId")]
)
data class Charge(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val type: ChargeType,
    /** Set when type == INSTALMENT, links back to the originating instalment row. */
    val instalmentId: Long? = null,
    /** Set when type == SERVICE, links back to the originating student-service row. */
    val studentServiceId: Long? = null,
    val description: String,
    val amountPaise: Long,
    val dueDateEpochDay: Long,
    val createdOnEpochDay: Long
)
