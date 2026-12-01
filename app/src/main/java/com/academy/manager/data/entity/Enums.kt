package com.academy.manager.data.entity

/** The four roles supported by the on-device login screen. */
enum class UserRole {
    OWNER, ACCOUNTS, FRONT_DESK, TRAINER
}

/** Lifecycle status of a student at the academy. */
enum class StudentStatus {
    ACTIVE, INACTIVE, COMPLETED
}

/** How an instalment / fee plan is split. */
enum class PlanType {
    FULL_PAYMENT, TWO_PART, THREE_PART, FOUR_PART, MONTHLY, CUSTOM
}

/** Payment mode recorded against a payment. */
enum class PaymentMode {
    CASH, UPI, CARD, CHEQUE
}

/** What a ledger charge is for. */
enum class ChargeType {
    INSTALMENT, SERVICE, OTHER
}

/** Attendance mark for a single student on a single day. Unmarked is represented by the
 *  absence of a row for that student/date, never stored as its own enum value, so it can be
 *  told apart from an explicit Absent mark. */
enum class AttendanceMark {
    PRESENT, ABSENT, LATE
}

/** Which add-on service a student has opted into. */
enum class ServiceType {
    FOOD, HOSTEL, TRANSPORT
}

/** Kinds of entries that can land in the audit log. */
enum class AuditAction {
    PAYMENT_RECORDED, PAYMENT_REVERSED, ADJUSTMENT_APPLIED, REFUND_ISSUED,
    ATTENDANCE_MARKED, ATTENDANCE_EDITED, ADMISSION_CREATED, PROMISE_LOGGED,
    STUDENT_STATUS_CHANGED, DEMO_DATA_RESET
}
