package com.academy.manager.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** All dates in the database are stored as epoch-day Longs (LocalDate.toEpochDay()) — simple
 *  integers that sort and compare correctly with no timezone ambiguity. */
object DateUtil {
    private val displayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
    private val shortFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM")

    fun today(): Long = LocalDate.now().toEpochDay()

    fun toEpochDay(date: LocalDate): Long = date.toEpochDay()

    fun toLocalDate(epochDay: Long): LocalDate = LocalDate.ofEpochDay(epochDay)

    fun format(epochDay: Long): String = toLocalDate(epochDay).format(displayFormatter)

    fun formatShort(epochDay: Long): String = toLocalDate(epochDay).format(shortFormatter)

    fun isOverdue(dueDateEpochDay: Long): Boolean = dueDateEpochDay < today()
}
