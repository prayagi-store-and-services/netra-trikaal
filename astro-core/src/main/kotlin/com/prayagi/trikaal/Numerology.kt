package com.prayagi.trikaal

import java.time.LocalDate

object NumerologyEngine {
    private fun reduceNumber(n: Int): Int {
        var sum = n
        while (sum > 9 && sum != 11 && sum != 22 && sum != 33) {
            var temp = 0
            var s = sum
            while (s > 0) {
                temp += s % 10
                s /= 10
            }
            sum = temp
        }
        return sum
    }

    fun calculateLifePath(dob: LocalDate): Int {
        val y = reduceNumber(dob.year)
        val m = reduceNumber(dob.monthValue)
        val d = reduceNumber(dob.dayOfMonth)
        return reduceNumber(y + m + d)
    }

    fun calculateDestiny(fullName: String): Int {
        var sum = 0
        for (ch in fullName.uppercase()) {
            val v = when (ch) {
                'A', 'J', 'S' -> 1
                'B', 'K', 'T' -> 2
                'C', 'L', 'U' -> 3
                'D', 'M', 'V' -> 4
                'E', 'N', 'W' -> 5
                'F', 'O', 'X' -> 6
                'G', 'P', 'Y' -> 7
                'H', 'Q', 'Z' -> 8
                'I', 'R' -> 9
                else -> 0
            }
            sum += v
        }
        if (sum == 0) return 1
        return reduceNumber(sum)
    }

    fun lifePathMeaning(n: Int): String = when (n) {
        1 -> "The Leader: Independent, innovative, ambitious, and pioneering."
        2 -> "The Peacemaker: Diplomatic, empathetic, cooperative, and intuitive."
        3 -> "The Communicator: Creative, expressive, optimistic, and artistic."
        4 -> "The Builder: Practical, disciplined, hardworking, and reliable."
        5 -> "The Freedom Seeker: Adventurous, versatile, dynamic, and freedom-loving."
        6 -> "The Nurturer: Responsible, caring, harmonious, and family-oriented."
        7 -> "The Seeker: Analytical, spiritual, wise, and introspective."
        8 -> "The Powerhouse: Ambitious, business-minded, authoritative, and successful."
        9 -> "The Humanitarian: Compassionate, generous, idealistic, and selfless."
        11 -> "The Master Intuitive: Inspiring, spiritual visionary, and highly intuitive."
        22 -> "The Master Builder: Turning grand visions into practical reality."
        else -> "Unique life path with specialized spiritual growth."
    }

    fun destinyMeaning(n: Int): String = when (n) {
        1 -> "Destined to lead, innovate, and stand out on your own terms."
        2 -> "Destined to bring people together, foster harmony, and mediate."
        3 -> "Destined to inspire through creative expression, art, or communication."
        4 -> "Destined to build solid foundations, organize, and create lasting value."
        5 -> "Destined to experience freedom, travel, and embrace dynamic change."
        6 -> "Destined to serve, heal, nurture, and bring love to families and communities."
        7 -> "Destined to uncover deep truths, study, and share spiritual wisdom."
        8 -> "Destined to achieve material success, leadership, and financial abundance."
        9 -> "Destined to uplift humanity, practice universal love, and guide others."
        else -> "Destined for profound spiritual and personal transformation."
    }
}
