package com.academy.manager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A demo login user. No passwords — this is a fully offline, single-device demo app. */
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val displayName: String,
    val role: UserRole
)
