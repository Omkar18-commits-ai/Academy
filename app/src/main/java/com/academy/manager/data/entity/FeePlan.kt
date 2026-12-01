package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** The per-student fee plan: a chosen split of a total fee amount into instalments. */
@Entity(
    tableName = "fee_plans",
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
data class FeePlan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val planType: PlanType,
    val totalAmountPaise: Long,
    val createdOnEpochDay: Long
)
