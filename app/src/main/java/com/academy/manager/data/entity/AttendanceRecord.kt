package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** One attendance mark for one student on one calendar day. The absence of a row for a
 *  given (studentId, dateEpochDay) pair means "unmarked" — distinct from an explicit
 *  [AttendanceMark.ABSENT] row. */
@Entity(
    tableName = "attendance_records",
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("dateEpochDay"), Index(value = ["studentId", "dateEpochDay"], unique = true)]
)
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val dateEpochDay: Long,
    val batch: String,
    val mark: AttendanceMark,
    val markedByUserId: Long,
    val lastEditedOnEpochDay: Long
)
