package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A course-level default fee: total amount and the standard number of instalments. */
@Entity(tableName = "fee_templates")
data class FeeTemplate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val course: String,
    val totalAmountPaise: Long,
    val standardInstalmentCount: Int
)
