package com.academy.manager.data.repository

import com.academy.manager.data.db.AppDatabase
import com.academy.manager.data.entity.AttendanceMark
import com.academy.manager.data.entity.AttendanceRecord
import com.academy.manager.data.entity.AuditAction
import com.academy.manager.data.entity.AuditLog
import com.academy.manager.data.entity.UserRole
import com.academy.manager.util.DateUtil
import kotlinx.coroutines.flow.Flow

class AttendanceRepository(private val db: AppDatabase) {

    fun observeForBatchAndDate(batch: String, dateEpochDay: Long): Flow<List<AttendanceRecord>> =
        db.attendanceDao().observeForBatchAndDate(batch, dateEpochDay)

    fun observeForStudent(studentId: Long): Flow<List<AttendanceRecord>> =
        db.attendanceDao().observeForStudent(studentId)

    suspend fun getForStudentRange(studentId: Long, fromDay: Long, toDay: Long): List<AttendanceRecord> =
        db.attendanceDao().getForStudentRange(studentId, fromDay, toDay)

    suspend fun getForDate(dateEpochDay: Long): List<AttendanceRecord> = db.attendanceDao().getForDate(dateEpochDay)

    suspend fun getAll(): List<AttendanceRecord> = db.attendanceDao().getAll()

    /** Marks or re-marks one student's attendance for one day. Every edit — first mark or a
     *  change to an existing mark — writes an [AuditLog] row, since attendance edits are one
     *  of the explicitly audited actions. */
    suspend fun setMark(
        studentId: Long,
        batch: String,
        dateEpochDay: Long,
        mark: AttendanceMark,
        isEdit: Boolean,
        userId: Long,
        role: UserRole
    ) {
        db.attendanceDao().upsert(
            AttendanceRecord(
                studentId = studentId,
                dateEpochDay = dateEpochDay,
                batch = batch,
                mark = mark,
                markedByUserId = userId,
                lastEditedOnEpochDay = DateUtil.today()
            )
        )
        db.auditLogDao().insert(
            AuditLog(
                studentId = studentId,
                action = if (isEdit) AuditAction.ATTENDANCE_EDITED else AuditAction.ATTENDANCE_MARKED,
                description = "Attendance for ${DateUtil.format(dateEpochDay)} set to $mark",
                performedByUserId = userId,
                performedByRole = role,
                timestampEpochMillis = System.currentTimeMillis()
            )
        )
    }
}
