package com.academy.manager.data.logic

import com.academy.manager.data.entity.PlanType

/** A single planned instalment line, before it is persisted — just the shape of the split. */
data class InstalmentLine(
    val sequence: Int,
    val label: String,
    val dueDateEpochDay: Long,
    val dueAmountPaise: Long
)

/** Splits a total fee amount into due instalments for a chosen [PlanType]. This is the one
 *  place instalment-splitting math happens, so both the demo-data seeder and the real
 *  "Add Admission" flow stay perfectly consistent. All amounts are integer paise; any
 *  remainder from an uneven division is folded into the final instalment so the parts
 *  always sum exactly to [totalAmountPaise]. */
object FeePlanCalculator {

    private const val DAYS_PER_MONTH_APPROX = 30L

    fun buildInstalments(
        planType: PlanType,
        totalAmountPaise: Long,
        startDateEpochDay: Long,
        customCount: Int = 0
    ): List<InstalmentLine> {
        val count = when (planType) {
            PlanType.FULL_PAYMENT -> 1
            PlanType.TWO_PART -> 2
            PlanType.THREE_PART -> 3
            PlanType.FOUR_PART -> 4
            PlanType.MONTHLY -> 6
            PlanType.CUSTOM -> customCount.coerceAtLeast(1)
        }

        val baseShare = totalAmountPaise / count
        val remainder = totalAmountPaise - (baseShare * count)

        return (0 until count).map { index ->
            val isLast = index == count - 1
            val amount = if (isLast) baseShare + remainder else baseShare
            val dueDate = when (planType) {
                PlanType.FULL_PAYMENT -> startDateEpochDay
                PlanType.MONTHLY -> startDateEpochDay + index * DAYS_PER_MONTH_APPROX
                else -> startDateEpochDay + index * (DAYS_PER_MONTH_APPROX * 2)
            }
            val label = if (count == 1) "Full Payment" else "Instalment ${index + 1} of $count"
            InstalmentLine(
                sequence = index + 1,
                label = label,
                dueDateEpochDay = dueDate,
                dueAmountPaise = amount
            )
        }
    }
}
