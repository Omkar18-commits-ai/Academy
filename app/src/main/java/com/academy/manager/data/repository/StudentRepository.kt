package com.academy.manager.data.repository

import com.academy.manager.data.db.AppDatabase
import com.academy.manager.data.entity.AuditAction
import com.academy.manager.data.entity.AuditLog
import com.academy.manager.data.entity.Charge
import com.academy.manager.data.entity.ChargeType
import com.academy.manager.data.entity.FeePlan
import com.academy.manager.data.entity.Instalment
import com.academy.manager.data.entity.PlanType
import com.academy.manager.data.entity.ServiceType
import com.academy.manager.data.entity.Student
import com.academy.manager.data.entity.StudentService
import com.academy.manager.data.entity.StudentStatus
import com.academy.manager.data.entity.UserRole
import com.academy.manager.data.logic.FeePlanCalculator
import com.academy.manager.util.AvatarColors
import com.academy.manager.util.DateUtil
import kotlinx.coroutines.flow.Flow

class StudentRepository(private val db: AppDatabase) {

    fun observeAll(): Flow<List<Student>> = db.studentDao().observeAll()

    fun observeById(id: Long): Flow<Student?> = db.studentDao().observeById(id)

    fun search(query: String, batch: String, status: String): Flow<List<Student>> =
        db.studentDao().search(query, batch, status)

    fun observeBatches(): Flow<List<String>> = db.studentDao().observeAllBatches()

    fun observeActiveCount(): Flow<Int> = db.studentDao().observeActiveCount()

    suspend fun updateStatus(student: Student, newStatus: StudentStatus, userId: Long, role: UserRole) {
        db.studentDao().update(student.copy(status = newStatus))
        db.auditLogDao().insert(
            AuditLog(
                studentId = student.id,
                action = AuditAction.STUDENT_STATUS_CHANGED,
                description = "Status changed from ${student.status} to $newStatus",
                performedByUserId = userId,
                performedByRole = role,
                timestampEpochMillis = System.currentTimeMillis()
            )
        )
    }

    /** Creates a brand-new admission: the student row, a fee plan split into instalments via
     *  [FeePlanCalculator], one [Charge] per instalment, optional service add-ons with their
     *  own charges, and an audit trail entry — all in one call used by Add Admission. */
    suspend fun createAdmission(
        name: String,
        course: String,
        batch: String,
        phone: String,
        email: String,
        guardianName: String,
        guardianPhone: String,
        address: String,
        totalFeePaise: Long,
        planType: PlanType,
        customInstalmentCount: Int,
        services: List<Pair<ServiceType, Long>>,
        createdByUserId: Long,
        createdByRole: UserRole
    ): Long {
        val admissionDate = DateUtil.today()
        val student = Student(
            name = name,
            admissionDateEpochDay = admissionDate,
            course = course,
            batch = batch,
            phone = phone,
            email = email,
            guardianName = guardianName,
            guardianPhone = guardianPhone,
            address = address,
            status = StudentStatus.ACTIVE,
            avatarColorArgb = AvatarColors.forIndex(name.hashCode().and(0x7fffffff))
        )
        val studentId = db.studentDao().insert(student)

        val feePlanId = db.feePlanDao().insert(
            FeePlan(studentId = studentId, planType = planType, totalAmountPaise = totalFeePaise, createdOnEpochDay = admissionDate)
        )
        val lines = FeePlanCalculator.buildInstalments(planType, totalFeePaise, admissionDate, customInstalmentCount)
        for (line in lines) {
            val instalmentId = db.instalmentDao().insert(
                Instalment(
                    feePlanId = feePlanId,
                    sequence = line.sequence,
                    dueDateEpochDay = line.dueDateEpochDay,
                    dueAmountPaise = line.dueAmountPaise,
                    label = line.label
                )
            )
            db.chargeDao().insert(
                Charge(
                    studentId = studentId,
                    type = ChargeType.INSTALMENT,
                    instalmentId = instalmentId,
                    description = line.label,
                    amountPaise = line.dueAmountPaise,
                    dueDateEpochDay = line.dueDateEpochDay,
                    createdOnEpochDay = admissionDate
                )
            )
        }

        for ((type, monthlyAmount) in services) {
            val serviceId = db.studentServiceDao().insert(
                StudentService(studentId = studentId, type = type, monthlyAmountPaise = monthlyAmount, startedOnEpochDay = admissionDate)
            )
            db.chargeDao().insert(
                Charge(
                    studentId = studentId,
                    type = ChargeType.SERVICE,
                    studentServiceId = serviceId,
                    description = "${type.name.lowercase().replaceFirstChar { it.uppercase() }} charge - month 1",
                    amountPaise = monthlyAmount,
                    dueDateEpochDay = admissionDate,
                    createdOnEpochDay = admissionDate
                )
            )
        }

        db.auditLogDao().insert(
            AuditLog(
                studentId = studentId,
                action = AuditAction.ADMISSION_CREATED,
                description = "Admission created for $name in $course ($batch)",
                performedByUserId = createdByUserId,
                performedByRole = createdByRole,
                timestampEpochMillis = System.currentTimeMillis()
            )
        )

        return studentId
    }

    fun observeServices(studentId: Long): Flow<List<StudentService>> = db.studentServiceDao().observeForStudent(studentId)

    fun observeFeePlans(studentId: Long): Flow<List<FeePlan>> = db.feePlanDao().observeForStudent(studentId)

    fun observeInstalments(feePlanId: Long): Flow<List<Instalment>> = db.instalmentDao().observeForPlan(feePlanId)
}
