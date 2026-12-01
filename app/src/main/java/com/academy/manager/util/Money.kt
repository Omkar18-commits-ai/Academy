package com.academy.manager.util

import java.text.NumberFormat
import java.util.Locale

/** The whole app stores money as integer paise (1 rupee = 100 paise) to avoid floating point
 *  rounding errors anywhere in ledger math. These helpers convert to/from a display string. */
object Money {
    private val inrFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    fun rupeesToPaise(rupees: Long): Long = rupees * 100

    fun format(paise: Long): String {
        val rupees = paise / 100.0
        return inrFormat.format(rupees)
    }

    /** Formats without the currency symbol clutter, used in compact chart labels. */
    fun formatCompact(paise: Long): String {
        val rupees = paise / 100
        return when {
            rupees >= 10_000_000 -> String.format(Locale.US, "%.1fCr", rupees / 10_000_000.0)
            rupees >= 100_000 -> String.format(Locale.US, "%.1fL", rupees / 100_000.0)
            rupees >= 1_000 -> String.format(Locale.US, "%.1fK", rupees / 1_000.0)
            else -> rupees.toString()
        }
    }
}
