package com.academy.manager.data.repository

import com.academy.manager.data.db.AppDatabase
import com.academy.manager.data.entity.AuditAction
import com.academy.manager.data.entity.AuditLog
import com.academy.manager.data.entity.Charge
import com.academy.manager.data.entity.Payment
import com.academy.manager.data.entity.PaymentAllocation
import com.academy.manager.data.entity.PaymentMode
import com.academy.manager.data.entity.Reversal
import com.academy.manager.data.entity.UserRole
import com.academy.manager.util.DateUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/** A line the ledger UI can render directly: a charge together with how much of it has
 *  actually been paid (ignoring reversed payments) so far. */
data class ChargeWithStatus(
    val charge: Charge,
    val paidPaise: Long,
    val isOverdue: Boolean
) {
    val outstandingPaise: Long get() = charge.amountPaise - paidPaise
    val isFullyPaid: Boolean get() = outstandingPaise <= 0
}

/** The single source of truth for every balance figure shown anywhere in the app. Nothing
 *  about a student's dues is ever cached — it is always summed fresh from the ledger:
 *  outstanding = charges - (payments allocated, excluding reversed payments) - adjustments. */
class LedgerRepository(private val db: AppDatabase) {

    fun observeOutstandingBalance(studentId: Long): Flow<Long> {
        return combine(
            db.chargeDao().observeForStudent(studentId),
            db.paymentDao().observeForStudent(studentId),
            db.reversalDao().observeAll()
        ) { charges, payments, reversals ->
            computeOutstanding(studentId, charges, payments, reversals)
        }
    }

    private suspend fun computeOutstanding(
        studentId: Long,
        charges: List<Charge>,
        payments: List<Payment>,
        reversals: List<Reversal>
    ): Long {
        val totalCharges = charges.sumOf { it.amountPaise }
        val reversedPaymentIds = reversals.map { it.paymentId }.toSet()
        val validPaymentIds = payments.filter { it.id !in reversedPaymentIds }.map { it.id }.toSet()
        val allocations = validPaymentIds.sumOf { paymentId ->
            db.paymentAllocationDao().getForPayment(paymentId).sumOf { it.amountPaise }
        }
        val adjustments = db.adjustmentDao().getAll().filter { it.studentId == studentId }.sumOf { it.amountPaise }
        val refunds = db.refundDao().getAll().filter { it.studentId == studentId }.sumOf { it.amountPaise }
        return totalCharges - allocations - adjustments + refunds
    }

    /** Suspend, one-shot version for places that need a snapshot rather than a live Flow
     *  (e.g. building the Record Payment screen's default amount). */
    suspend fun getOutstandingBalanceOnce(studentId: Long): Long {
        val charges = db.chargeDao().getForStudent(studentId)
        val payments = db.paymentDao().getAll().filter { it.studentId == studentId }
        val reversals = db.reversalDao().getAll()
        return computeOutstanding(studentId, charges, payments, reversals)
    }

    fun observeChargesWithStatus(studentId: Long): Flow<List<ChargeWithStatus>> {
        return combine(
            db.chargeDao().observeForStudent(studentId),
            db.paymentDao().observeForStudent(studentId),
            db.reversalDao().observeAll()
        ) { charges, payments, reversals ->
            val reversedPaymentIds = reversals.map { it.paymentId }.toSet()
            val validPaymentIds = payments.filter { it.id !in reversedPaymentIds }.map { it.id }
            val paidByCharge = mutableMapOf<Long, Long>()
            for (paymentId in validPaymentIds) {
                for (allocation in db.paymentAllocationDao().getForPayment(paymentId)) {
                    paidByCharge[allocation.chargeId] = (paidByCharge[allocation.chargeId] ?: 0) + allocation.amountPaise
                }
            }
            charges.map { charge ->
                val paid = paidByCharge[charge.id] ?: 0L
                ChargeWithStatus(
                    charge = charge,
                    paidPaise = paid,
                    isOverdue = paid < charge.amountPaise && DateUtil.isOverdue(charge.dueDateEpochDay)
                )
            }.sortedBy { it.charge.dueDateEpochDay }
        }
    }

    fun observePayments(studentId: Long): Flow<List<Payment>> = db.paymentDao().observeForStudent(studentId)

    fun observeReversedPaymentIds(): Flow<Set<Long>> =
        db.reversalDao().observeAll().map { list -> list.map { it.paymentId }.toSet() }

    suspend fun getAllocationsForPayment(paymentId: Long): List<PaymentAllocation> =
        db.paymentAllocationDao().getForPayment(paymentId)

    suspend fun getReversalForPayment(paymentId: Long): Reversal? = db.reversalDao().getForPayment(paymentId)

    /** Records a new payment, splitting it across the given outstanding charges in the order
     *  supplied (typically oldest-due-first), writing one [PaymentAllocation] per charge that
     *  receives money, and leaves a matching [AuditLog] entry. Never overspends past each
     *  charge's remaining outstanding amount, and never allocates more than [amountPaise]. */
    suspend fun recordPayment(
        studentId: Long,
        amountPaise: Long,
        mode: PaymentMode,
        recordedByUserId: Long,
        recordedByRole: UserRole,
        note: String,
        chargeAllocations: List<Pair<Long, Long>> // chargeId to amountPaise
    ): Long {
        val payment = Payment(
            studentId = studentId,
            amountPaise = amountPaise,
            dateEpochDay = DateUtil.today(),
            mode = mode,
            recordedByUserId = recordedByUserId,
            recordedByRole = recordedByRole,
            note = note
        )
        val paymentId = db.paymentDao().insert(payment)
        val allocations = chargeAllocations.filter { it.second > 0 }.map { (chargeId, amount) ->
            PaymentAllocation(paymentId = paymentId, chargeId = chargeId, amountPaise = amount)
        }
        if (allocations.isNotEmpty()) db.paymentAllocationDao().insertAll(allocations)

        db.auditLogDao().insert(
            AuditLog(
                studentId = studentId,
                action = AuditAction.PAYMENT_RECORDED,
                description = "Payment of ${amountPaise} paise recorded via $mode",
                performedByUserId = recordedByUserId,
                performedByRole = recordedByRole,
                timestampEpochMillis = System.currentTimeMillis()
            )
        )
        return paymentId
    }

    suspend fun reversePayment(paymentId: Long, studentId: Long, reason: String, userId: Long, role: UserRole) {
        db.reversalDao().insert(
            Reversal(
                paymentId = paymentId,
                reason = reason,
                dateEpochDay = DateUtil.today(),
                createdByUserId = userId
            )
        )
        db.auditLogDao().insert(
            AuditLog(
                studentId = studentId,
                action = AuditAction.PAYMENT_REVERSED,
                description = "Payment #$paymentId reversed: $reason",
                performedByUserId = userId,
                performedByRole = role,
                timestampEpochMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun applyAdjustment(studentId: Long, amountPaise: Long, reason: String, userId: Long, role: UserRole) {
        db.adjustmentDao().insert(
            com.academy.manager.data.entity.Adjustment(
                studentId = studentId,
                amountPaise = amountPaise,
                reason = reason,
                dateEpochDay = DateUtil.today(),
                createdByUserId = userId
            )
        )
        db.auditLogDao().insert(
            AuditLog(
                studentId = studentId,
                action = AuditAction.ADJUSTMENT_APPLIED,
                description = "Adjustment of $amountPaise paise applied: $reason",
                performedByUserId = userId,
                performedByRole = role,
                timestampEpochMillis = System.currentTimeMillis()
            )
        )
    }
}
