package com.academy.manager.session

import com.academy.manager.data.entity.UserRole

/** Centralizes which role can see which screens/actions, matching the spec: Trainer sees
 *  attendance only; Front Desk sees admissions + fee overview but not full financial
 *  reports; Accounts and Owner see everything financial; only Owner can see Reports >
 *  Discounts/Refunds and Settings > danger zone. */
object RoleGates {
    fun canSeeDashboard(role: UserRole): Boolean = true

    fun canSeeStudents(role: UserRole): Boolean = role != UserRole.TRAINER

    fun canSeeAdmissions(role: UserRole): Boolean =
        role == UserRole.OWNER || role == UserRole.ACCOUNTS || role == UserRole.FRONT_DESK

    fun canRecordPayments(role: UserRole): Boolean =
        role == UserRole.OWNER || role == UserRole.ACCOUNTS || role == UserRole.FRONT_DESK

    fun canSeeFullFinancials(role: UserRole): Boolean =
        role == UserRole.OWNER || role == UserRole.ACCOUNTS

    fun canSeeAttendance(role: UserRole): Boolean = true

    fun canMarkAttendance(role: UserRole): Boolean =
        role == UserRole.TRAINER || role == UserRole.OWNER

    fun canSeeDueFollowUp(role: UserRole): Boolean = role != UserRole.TRAINER

    fun canSeeReports(role: UserRole): Boolean = role != UserRole.TRAINER

    fun canSeeDiscountsAndRefundsReport(role: UserRole): Boolean = role == UserRole.OWNER

    fun canApplyAdjustments(role: UserRole): Boolean = role == UserRole.OWNER

    fun canReversePayments(role: UserRole): Boolean = role == UserRole.OWNER || role == UserRole.ACCOUNTS

    fun canSeeSettings(role: UserRole): Boolean = true

    fun canSeeSettingsDangerZone(role: UserRole): Boolean = role == UserRole.OWNER
}
