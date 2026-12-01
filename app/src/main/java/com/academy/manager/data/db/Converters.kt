package com.academy.manager.data.db

import androidx.room.TypeConverter
import com.academy.manager.data.entity.AttendanceMark
import com.academy.manager.data.entity.AuditAction
import com.academy.manager.data.entity.ChargeType
import com.academy.manager.data.entity.PaymentMode
import com.academy.manager.data.entity.PlanType
import com.academy.manager.data.entity.ServiceType
import com.academy.manager.data.entity.StudentStatus
import com.academy.manager.data.entity.UserRole

/** All enums are stored as their plain name() string — simple, readable in a DB browser,
 *  and stable across refactors as long as the enum constant names aren't renamed. */
class Converters {
    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = UserRole.valueOf(value)

    @TypeConverter
    fun fromStudentStatus(value: StudentStatus): String = value.name

    @TypeConverter
    fun toStudentStatus(value: String): StudentStatus = StudentStatus.valueOf(value)

    @TypeConverter
    fun fromPlanType(value: PlanType): String = value.name

    @TypeConverter
    fun toPlanType(value: String): PlanType = PlanType.valueOf(value)

    @TypeConverter
    fun fromPaymentMode(value: PaymentMode): String = value.name

    @TypeConverter
    fun toPaymentMode(value: String): PaymentMode = PaymentMode.valueOf(value)

    @TypeConverter
    fun fromChargeType(value: ChargeType): String = value.name

    @TypeConverter
    fun toChargeType(value: String): ChargeType = ChargeType.valueOf(value)

    @TypeConverter
    fun fromAttendanceMark(value: AttendanceMark): String = value.name

    @TypeConverter
    fun toAttendanceMark(value: String): AttendanceMark = AttendanceMark.valueOf(value)

    @TypeConverter
    fun fromServiceType(value: ServiceType): String = value.name

    @TypeConverter
    fun toServiceType(value: String): ServiceType = ServiceType.valueOf(value)

    @TypeConverter
    fun fromAuditAction(value: AuditAction): String = value.name

    @TypeConverter
    fun toAuditAction(value: String): AuditAction = AuditAction.valueOf(value)
}
