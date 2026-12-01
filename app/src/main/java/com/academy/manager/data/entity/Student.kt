package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val admissionDateEpochDay: Long,
    val course: String,
    val batch: String,
    val phone: String,
    val email: String,
    val guardianName: String,
    val guardianPhone: String,
    val address: String,
    val status: StudentStatus = StudentStatus.ACTIVE,
    /** ARGB color used to render the generated initials avatar consistently. */
    val avatarColorArgb: Long
)
