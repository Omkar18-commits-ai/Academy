package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** An immutable audit trail row. Written whenever a payment, reversal, adjustment,
 *  attendance edit, or other sensitive action happens. Never updated or deleted. */
@Entity(
    tableName = "audit_logs",
    indices = [Index("studentId"), Index("timestampEpochMillis")]
)
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Null for app-wide actions not tied to a single student (e.g. demo data reset). */
    val studentId: Long? = null,
    val action: AuditAction,
    val description: String,
    val performedByUserId: Long,
    val performedByRole: UserRole,
    val timestampEpochMillis: Long
)
