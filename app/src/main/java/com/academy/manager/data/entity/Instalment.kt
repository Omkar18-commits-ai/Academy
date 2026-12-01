package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** One due instalment belonging to a fee plan. Each instalment generates exactly one
 *  [Charge] of type [ChargeType.INSTALMENT] when the plan is created. */
@Entity(
    tableName = "instalments",
    foreignKeys = [
        ForeignKey(
            entity = FeePlan::class,
            parentColumns = ["id"],
            childColumns = ["feePlanId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("feePlanId")]
)
data class Instalment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val feePlanId: Long,
    val sequence: Int,
    val dueDateEpochDay: Long,
    val dueAmountPaise: Long,
    val label: String
)
