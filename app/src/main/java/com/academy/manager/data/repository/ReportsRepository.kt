package com.academy.manager.data.repository

import com.academy.manager.data.db.AppDatabase
import com.academy.manager.data.entity.AttendanceMark
import com.academy.manager.data.entity.StudentStatus
import com.academy.manager.util.DateUtil

data class CollectionPoint(val dayLabel: String, val amountPaise: Long)
data class OutstandingByBatch(val batch: String, val outstandingPaise: Long)
data class OverdueStudentRow(val studentId: Long, val name: String, val outstandingPaise: Long, val daysOverdue: Long)
data class AttendanceSummary(val present: Int, val absent: Int, val late: Int, val unmarked: Int, val totalActive: Int) {
    val markedTotal: Int get() = present + absent + late
    val presentPct: Int get() = if (markedTotal == 0) 0 else (present * 100) / markedTotal
}

/** Builds the four on-screen reports. These are deliberately one-shot snapshot computations
 *  (not Flows) — the Reports screen pulls fresh numbers on open / pull-to-refresh, which is
 *  simple to reason about and fast enough for a few hundred rows of local demo data. */
class ReportsRepository(private val db: AppDatabase, private val ledgerRepository: LedgerRepository) {

    suspend fun collectionsOverLast30Days(): List<CollectionPoint> {
        val today = DateUtil.today()
        val payments = db.paymentDao().getAll()
        val reversedIds = db.reversalDao().getAll().map { it.paymentId }.toSet()
        val valid = payments.filter { it.id !in reversedIds }
        val byDay = valid.groupBy { it.dateEpochDay }.mapValues { it.value.sumOf { p -> p.amountPaise } }
        return (29 downTo 0).map { offset ->
            val day = today - offset
            CollectionPoint(DateUtil.formatShort(day), byDay[day] ?: 0L)
        }
    }

    suspend fun outstandingByBatch(): List<OutstandingByBatch> {
        val students = db.studentDao().getAllSnapshot()
        return students
            .groupBy { it.batch }
            .map { (batch, group) ->
                val total = group.sumOf { ledgerRepository.getOutstandingBalanceOnce(it.id) }
                OutstandingByBatch(batch, total)
            }
            .sortedByDescending { it.outstandingPaise }
    }

    suspend fun overdueList(): List<OverdueStudentRow> {
        val today = DateUtil.today()
        val students = db.studentDao().getAllSnapshot().associateBy { it.id }
        val charges = db.chargeDao().getAll()
        val reversedIds = db.reversalDao().getAll().map { it.paymentId }.toSet()
        val payments = db.paymentDao().getAll().filter { it.id !in reversedIds }.associateBy { it.id }
        val allocationsByCharge = mutableMapOf<Long, Long>()
        for (paymentId in payments.keys) {
            for (allocation in db.paymentAllocationDao().getForPayment(paymentId)) {
                allocationsByCharge[allocation.chargeId] = (allocationsByCharge[allocation.chargeId] ?: 0) + allocation.amountPaise
            }
        }
        val overdueByStudent = mutableMapOf<Long, MutableList<com.academy.manager.data.entity.Charge>>()
        for (charge in charges) {
            val paid = allocationsByCharge[charge.id] ?: 0L
            if (paid < charge.amountPaise && charge.dueDateEpochDay < today) {
                overdueByStudent.getOrPut(charge.studentId) { mutableListOf() }.add(charge)
            }
        }
        return overdueByStudent.mapNotNull { (studentId, chargeList) ->
            val student = students[studentId] ?: return@mapNotNull null
            val outstanding = chargeList.sumOf { it.amountPaise - (allocationsByCharge[it.id] ?: 0L) }
            val oldestDue = chargeList.minOf { it.dueDateEpochDay }
            OverdueStudentRow(studentId, student.name, outstanding, today - oldestDue)
        }.sortedByDescending { it.daysOverdue }
    }

    suspend fun todaysAttendanceSummary(): AttendanceSummary {
        val today = DateUtil.today()
        val records = db.attendanceDao().getForDate(today)
        val activeCount = db.studentDao().getAllSnapshot().count { it.status == StudentStatus.ACTIVE }
        val present = records.count { it.mark == AttendanceMark.PRESENT }
        val absent = records.count { it.mark == AttendanceMark.ABSENT }
        val late = records.count { it.mark == AttendanceMark.LATE }
        val unmarked = (activeCount - records.size).coerceAtLeast(0)
        return AttendanceSummary(present, absent, late, unmarked, activeCount)
    }
}
