package com.academy.manager.data.seed

import com.academy.manager.data.db.AppDatabase
import com.academy.manager.data.entity.Adjustment
import com.academy.manager.data.entity.AttendanceMark
import com.academy.manager.data.entity.AttendanceRecord
import com.academy.manager.data.entity.AuditAction
import com.academy.manager.data.entity.AuditLog
import com.academy.manager.data.entity.Charge
import com.academy.manager.data.entity.ChargeType
import com.academy.manager.data.entity.FeePlan
import com.academy.manager.data.entity.FeeTemplate
import com.academy.manager.data.entity.PaymentMode
import com.academy.manager.data.entity.PlanType
import com.academy.manager.data.entity.Payment
import com.academy.manager.data.entity.PaymentAllocation
import com.academy.manager.data.entity.PromiseToPay
import com.academy.manager.data.entity.Reversal
import com.academy.manager.data.entity.ServiceType
import com.academy.manager.data.entity.Student
import com.academy.manager.data.entity.StudentService
import com.academy.manager.data.entity.StudentStatus
import com.academy.manager.data.entity.User
import com.academy.manager.data.entity.UserRole
import com.academy.manager.data.logic.FeePlanCalculator
import com.academy.manager.util.AvatarColors
import com.academy.manager.util.DateUtil
import kotlin.random.Random

/** Seeds the database with exactly 100 fictional students, 4 demo login users, varied fee
 *  plans/ledger history and 30-60 days of attendance history. Uses a fixed [Random] seed so
 *  the demo is deterministic across installs and across the "Reset Demo Data" action, while
 *  still looking organically varied thanks to the randomization. All names are invented. */
class DemoDataSeeder(private val db: AppDatabase) {

    private val rng = Random(42)
    private val today = DateUtil.today()

    private val cities = listOf(
        "Delhi", "Pune", "Dehradun", "Lucknow", "Jaipur", "Chandigarh", "Indore", "Bhopal",
        "Allahabad", "Patna", "Ranchi", "Nagpur", "Meerut", "Kanpur", "Jodhpur"
    )

    private enum class Scenario { FULLY_PAID, ON_TRACK, OVERDUE_1, OVERDUE_2, WITH_DISCOUNT, WITH_REVERSAL, NO_PAYMENTS_YET }
    private enum class AttendanceTier { HIGH, MEDIUM, LOW }

    private data class StaffIds(val owner: Long, val accounts: Long, val frontDesk: Long, val trainer: Long)

    suspend fun seed() {
        if (db.studentDao().count() > 0) return // already seeded
        seedFresh()
    }

    /** Wipes every table and reseeds from scratch. Used by Settings > Reset Demo Data. */
    suspend fun resetAndReseed() {
        db.clearAllTables()
        seedFresh()
    }

    private suspend fun seedFresh() {
        val staff = seedUsers()
        val templates = seedFeeTemplates()

        val scenarios = buildScenarioAssignments()

        for (i in 0 until 100) {
            seedOneStudent(i, scenarios[i], staff, templates)
        }
    }

    private suspend fun seedUsers(): StaffIds {
        val owner = db.userDao().insert(User(displayName = "Col. R. Sharma (Owner)", role = UserRole.OWNER))
        val accounts = db.userDao().insert(User(displayName = "Priya Nair (Accounts)", role = UserRole.ACCOUNTS))
        val frontDesk = db.userDao().insert(User(displayName = "Arjun Mehta (Front Desk)", role = UserRole.FRONT_DESK))
        val trainer = db.userDao().insert(User(displayName = "Capt. S. Verma (Trainer)", role = UserRole.TRAINER))
        return StaffIds(owner, accounts, frontDesk, trainer)
    }

    private suspend fun seedFeeTemplates(): Map<String, FeeTemplate> {
        val defs = listOf(
            Triple("NDA Foundation", 90_000L, 4),
            Triple("CDS Intensive", 75_000L, 3),
            Triple("AFCAT Batch", 60_000L, 2),
            Triple("SSB Interview Prep", 45_000L, 2)
        )
        val result = mutableMapOf<String, FeeTemplate>()
        for ((course, rupees, count) in defs) {
            val template = FeeTemplate(course = course, totalAmountPaise = rupees * 100, standardInstalmentCount = count)
            val id = db.feeTemplateDao().insert(template)
            result[course] = template.copy(id = id)
        }
        return result
    }

    /** Builds a shuffled list of 100 scenario tags with fixed counts, so the mix of financial
     *  situations is realistic and repeatable. */
    private fun buildScenarioAssignments(): List<Scenario> {
        val list = mutableListOf<Scenario>()
        repeat(25) { list += Scenario.FULLY_PAID }
        repeat(30) { list += Scenario.ON_TRACK }
        repeat(20) { list += Scenario.OVERDUE_1 }
        repeat(10) { list += Scenario.OVERDUE_2 }
        repeat(8) { list += Scenario.WITH_DISCOUNT }
        repeat(4) { list += Scenario.WITH_REVERSAL }
        repeat(3) { list += Scenario.NO_PAYMENTS_YET }
        return list.shuffled(rng)
    }

    private suspend fun seedOneStudent(
        index: Int,
        scenario: Scenario,
        staff: StaffIds,
        templates: Map<String, FeeTemplate>
    ) {
        val firstName = NameData.firstNames[rng.nextInt(NameData.firstNames.size)]
        val lastName = NameData.lastNames[rng.nextInt(NameData.lastNames.size)]
        val fullName = "$firstName $lastName"
        val course = NameData.courses[rng.nextInt(NameData.courses.size)]
        val batch = NameData.batchFor(
            course,
            'A' + rng.nextInt(3),
            NameData.batchSuffixes[rng.nextInt(NameData.batchSuffixes.size)]
        )

        val admissionDayOffset = if (scenario == Scenario.NO_PAYMENTS_YET) {
            rng.nextLong(0, 20)
        } else {
            rng.nextLong(30, 548)
        }
        val admissionDate = today - admissionDayOffset
        val city = cities[rng.nextInt(cities.size)]

        val phone = randomPhone()
        val guardianFirst = NameData.firstNames[rng.nextInt(NameData.firstNames.size)]
        val guardianPhone = randomPhone()

        val baseStatus = decideStatus(scenario, admissionDayOffset)

        val student = Student(
            name = fullName,
            admissionDateEpochDay = admissionDate,
            course = course,
            batch = batch,
            phone = phone,
            email = "${firstName.lowercase()}.${lastName.lowercase()}$index@example.com",
            guardianName = "$guardianFirst $lastName",
            guardianPhone = guardianPhone,
            address = "House ${rng.nextInt(1, 300)}, Sector ${rng.nextInt(1, 40)}, $city",
            status = baseStatus,
            avatarColorArgb = AvatarColors.forIndex(index)
        )
        val studentId = db.studentDao().insert(student)

        auditLog(studentId, AuditAction.ADMISSION_CREATED, "Admission created for $fullName in $course ($batch)", staff.frontDesk, UserRole.FRONT_DESK, admissionDate)

        val template = templates.getValue(course)
        val planType = when (scenario) {
            Scenario.NO_PAYMENTS_YET -> PlanType.MONTHLY
            else -> PlanType.entries.filter { it != PlanType.CUSTOM }[rng.nextInt(5)]
        }

        val feePlan = FeePlan(
            studentId = studentId,
            planType = planType,
            totalAmountPaise = template.totalAmountPaise,
            createdOnEpochDay = admissionDate
        )
        val feePlanId = db.feePlanDao().insert(feePlan)

        val lines = FeePlanCalculator.buildInstalments(planType, template.totalAmountPaise, admissionDate)
        val instalmentIds = lines.map { line ->
            db.instalmentDao().insert(
                com.academy.manager.data.entity.Instalment(
                    feePlanId = feePlanId,
                    sequence = line.sequence,
                    dueDateEpochDay = line.dueDateEpochDay,
                    dueAmountPaise = line.dueAmountPaise,
                    label = line.label
                )
            )
        }

        val chargeIds = lines.mapIndexed { i, line ->
            db.chargeDao().insert(
                Charge(
                    studentId = studentId,
                    type = ChargeType.INSTALMENT,
                    instalmentId = instalmentIds[i],
                    description = line.label,
                    amountPaise = line.dueAmountPaise,
                    dueDateEpochDay = line.dueDateEpochDay,
                    createdOnEpochDay = admissionDate
                )
            )
        }

        applyScenario(scenario, studentId, chargeIds, lines.map { it.dueAmountPaise }, lines.map { it.dueDateEpochDay }, staff)

        maybeAddServices(studentId, admissionDate, staff)
        maybeAddPromise(scenario, studentId, staff)
        seedAttendance(studentId, admissionDate, batch, staff.trainer, baseStatus)
    }

    private fun decideStatus(scenario: Scenario, admissionDayOffset: Long): StudentStatus {
        return when {
            scenario == Scenario.FULLY_PAID && admissionDayOffset > 400 && rng.nextInt(100) < 35 -> StudentStatus.COMPLETED
            rng.nextInt(100) < 6 -> StudentStatus.INACTIVE
            else -> StudentStatus.ACTIVE
        }
    }

    private suspend fun applyScenario(
        scenario: Scenario,
        studentId: Long,
        chargeIds: List<Long>,
        amounts: List<Long>,
        dueDates: List<Long>,
        staff: StaffIds
    ) {
        when (scenario) {
            Scenario.FULLY_PAID -> {
                chargeIds.indices.forEach { i -> payCharge(studentId, chargeIds[i], amounts[i], dueDates[i], staff, onTime = true) }
            }
            Scenario.ON_TRACK -> {
                chargeIds.indices.forEach { i ->
                    if (dueDates[i] <= today) payCharge(studentId, chargeIds[i], amounts[i], dueDates[i], staff, onTime = true)
                }
            }
            Scenario.OVERDUE_1, Scenario.OVERDUE_2 -> {
                val skipCount = if (scenario == Scenario.OVERDUE_1) 1 else 2
                val pastDueIndices = dueDates.indices.filter { dueDates[it] <= today }
                val toSkip = pastDueIndices.takeLast(skipCount.coerceAtMost(pastDueIndices.size)).toSet()
                dueDates.indices.forEach { i ->
                    if (dueDates[i] <= today && i !in toSkip) {
                        payCharge(studentId, chargeIds[i], amounts[i], dueDates[i], staff, onTime = true)
                    }
                }
            }
            Scenario.WITH_DISCOUNT -> {
                val discount = (amounts.sum() * rng.nextInt(5, 15) / 100L)
                db.adjustmentDao().insert(
                    Adjustment(
                        studentId = studentId,
                        amountPaise = discount,
                        reason = listOf("Early-bird discount", "Sibling discount", "Merit scholarship").random(rng),
                        dateEpochDay = dueDates.first(),
                        createdByUserId = staff.owner
                    )
                )
                auditLog(studentId, AuditAction.ADJUSTMENT_APPLIED, "Discount of paise $discount applied", staff.owner, UserRole.OWNER, dueDates.first())
                chargeIds.indices.forEach { i ->
                    if (dueDates[i] <= today) payCharge(studentId, chargeIds[i], amounts[i], dueDates[i], staff, onTime = true)
                }
            }
            Scenario.WITH_REVERSAL -> {
                chargeIds.indices.forEach { i ->
                    if (dueDates[i] <= today) payCharge(studentId, chargeIds[i], amounts[i], dueDates[i], staff, onTime = true)
                }
                // Pick the first payment made for this student and reverse + re-record it.
                val allPayments = db.paymentDao().getAll().filter { it.studentId == studentId }
                val toReverse = allPayments.minByOrNull { it.dateEpochDay }
                if (toReverse != null) {
                    db.reversalDao().insert(
                        Reversal(
                            paymentId = toReverse.id,
                            reason = "Recorded against wrong student, corrected",
                            dateEpochDay = (toReverse.dateEpochDay + 1).coerceAtMost(today),
                            createdByUserId = staff.accounts
                        )
                    )
                    auditLog(studentId, AuditAction.PAYMENT_REVERSED, "Payment of ${toReverse.amountPaise} paise reversed", staff.accounts, UserRole.ACCOUNTS, toReverse.dateEpochDay + 1)
                    // Re-record the correct payment so the student's balance still looks sane.
                    val allocs = db.paymentAllocationDao().getForPayment(toReverse.id)
                    val chargeId = allocs.firstOrNull()?.chargeId
                    if (chargeId != null) {
                        payCharge(studentId, chargeId, toReverse.amountPaise, toReverse.dateEpochDay, staff, onTime = true)
                    }
                }
            }
            Scenario.NO_PAYMENTS_YET -> { /* nothing paid yet, by design */ }
        }
    }

    private suspend fun payCharge(
        studentId: Long,
        chargeId: Long,
        amountPaise: Long,
        dueDateEpochDay: Long,
        staff: StaffIds,
        onTime: Boolean
    ) {
        val payDate = if (onTime) (dueDateEpochDay - rng.nextLong(0, 5)).coerceIn(0, today) else dueDateEpochDay
        val mode = PaymentMode.entries[rng.nextInt(PaymentMode.entries.size)]
        val recorder = listOf(staff.accounts to UserRole.ACCOUNTS, staff.frontDesk to UserRole.FRONT_DESK).random(rng)
        val payment = Payment(
            studentId = studentId,
            amountPaise = amountPaise,
            dateEpochDay = payDate,
            mode = mode,
            recordedByUserId = recorder.first,
            recordedByRole = recorder.second
        )
        val paymentId = db.paymentDao().insert(payment)
        db.paymentAllocationDao().insert(PaymentAllocation(paymentId = paymentId, chargeId = chargeId, amountPaise = amountPaise))
        auditLog(studentId, AuditAction.PAYMENT_RECORDED, "Payment of $amountPaise paise recorded via $mode", recorder.first, recorder.second, payDate)
    }

    private suspend fun maybeAddServices(studentId: Long, admissionDate: Long, staff: StaffIds) {
        if (rng.nextInt(100) >= 40) return
        val count = rng.nextInt(1, 3)
        val chosen = ServiceType.entries.shuffled(rng).take(count)
        for (type in chosen) {
            val monthly = when (type) {
                ServiceType.FOOD -> 3500L
                ServiceType.HOSTEL -> 6000L
                ServiceType.TRANSPORT -> 1800L
            } * 100
            val serviceId = db.studentServiceDao().insert(
                StudentService(studentId = studentId, type = type, monthlyAmountPaise = monthly, startedOnEpochDay = admissionDate)
            )
            val monthsElapsed = (((today - admissionDate) / 30).toInt()).coerceIn(1, 3)
            for (m in 0 until monthsElapsed) {
                val dueDate = admissionDate + m * 30
                val chargeId = db.chargeDao().insert(
                    Charge(
                        studentId = studentId,
                        type = ChargeType.SERVICE,
                        studentServiceId = serviceId,
                        description = "${type.name.lowercase().replaceFirstChar { it.uppercase() }} charge - month ${m + 1}",
                        amountPaise = monthly,
                        dueDateEpochDay = dueDate,
                        createdOnEpochDay = dueDate
                    )
                )
                if (rng.nextBoolean()) {
                    payCharge(studentId, chargeId, monthly, dueDate, staff, onTime = true)
                }
            }
        }
    }

    private suspend fun maybeAddPromise(scenario: Scenario, studentId: Long, staff: StaffIds) {
        val isOverdue = scenario == Scenario.OVERDUE_1 || scenario == Scenario.OVERDUE_2
        if (!isOverdue || rng.nextInt(100) >= 50) return
        val promisedDate = today + rng.nextLong(1, 10)
        val creator = listOf(staff.frontDesk to UserRole.FRONT_DESK, staff.accounts to UserRole.ACCOUNTS).random(rng)
        db.promiseToPayDao().insert(
            PromiseToPay(
                studentId = studentId,
                note = listOf(
                    "Guardian promised to clear dues after salary credit",
                    "Student will pay in cash on next visit",
                    "Family requested a short extension",
                    "Payment promised via UPI by the given date"
                ).random(rng),
                promisedDateEpochDay = promisedDate,
                createdOnEpochDay = today,
                createdByUserId = creator.first
            )
        )
        auditLog(studentId, AuditAction.PROMISE_LOGGED, "Promise-to-pay logged for ${DateUtil.format(promisedDate)}", creator.first, creator.second, today)
    }

    private suspend fun seedAttendance(studentId: Long, admissionDate: Long, batch: String, trainerId: Long, status: StudentStatus) {
        if (status == StudentStatus.INACTIVE) return
        val tierRoll = rng.nextInt(100)
        val tier = when {
            tierRoll < 40 -> AttendanceTier.HIGH
            tierRoll < 80 -> AttendanceTier.MEDIUM
            else -> AttendanceTier.LOW
        }
        val lookbackDays = 45L
        val startDay = maxOf(admissionDate, today - lookbackDays)
        val records = mutableListOf<AttendanceRecord>()
        var day = startDay
        while (day <= today) {
            val dow = DateUtil.toLocalDate(day).dayOfWeek.value // 1=Mon .. 7=Sun
            if (dow in 1..6) { // classes run Monday-Saturday
                val markProbability = when (tier) {
                    AttendanceTier.HIGH -> 95
                    AttendanceTier.MEDIUM -> 75
                    AttendanceTier.LOW -> 55
                }
                if (rng.nextInt(100) < markProbability) {
                    val mark = when (tier) {
                        AttendanceTier.HIGH -> weightedMark(85, 8, 7)
                        AttendanceTier.MEDIUM -> weightedMark(60, 25, 15)
                        AttendanceTier.LOW -> weightedMark(45, 40, 15)
                    }
                    records += AttendanceRecord(
                        studentId = studentId,
                        dateEpochDay = day,
                        batch = batch,
                        mark = mark,
                        markedByUserId = trainerId,
                        lastEditedOnEpochDay = day
                    )
                }
                // else: left unmarked on purpose, to show the distinct "--" state
            }
            day += 1
        }
        if (records.isNotEmpty()) db.attendanceDao().upsertAll(records)
    }

    private fun weightedMark(presentPct: Int, absentPct: Int, latePct: Int): AttendanceMark {
        val roll = rng.nextInt(presentPct + absentPct + latePct)
        return when {
            roll < presentPct -> AttendanceMark.PRESENT
            roll < presentPct + absentPct -> AttendanceMark.ABSENT
            else -> AttendanceMark.LATE
        }
    }

    private fun randomPhone(): String {
        val leading = listOf('6', '7', '8', '9')[rng.nextInt(4)]
        val rest = (0 until 9).map { rng.nextInt(10) }.joinToString("")
        return "$leading$rest"
    }

    private suspend fun auditLog(
        studentId: Long?,
        action: AuditAction,
        description: String,
        userId: Long,
        role: UserRole,
        dayForTimestamp: Long
    ) {
        db.auditLogDao().insert(
            AuditLog(
                studentId = studentId,
                action = action,
                description = description,
                performedByUserId = userId,
                performedByRole = role,
                timestampEpochMillis = DateUtil.toLocalDate(dayForTimestamp).atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
            )
        )
    }
}
