package com.academy.manager.util

/** A small fixed palette of pleasant, distinguishable colors used for generated-initials
 *  student avatars. Stored per-student as an ARGB Long so the color stays stable. */
object AvatarColors {
    val palette: List<Long> = listOf(
        0xFF1E3A5F, 0xFFB8860B, 0xFF2E7D32, 0xFF6A1B9A, 0xFFC62828,
        0xFF00796B, 0xFF4527A0, 0xFFAD6800, 0xFF37474F, 0xFF283593,
        0xFF00838F, 0xFF8E24AA, 0xFF558B2F, 0xFFD84315, 0xFF5D4037
    )

    fun forIndex(index: Int): Long = palette[index % palette.size]

    fun initialsOf(name: String): String {
        val parts = name.trim().split(" ").filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
        }
    }
}
