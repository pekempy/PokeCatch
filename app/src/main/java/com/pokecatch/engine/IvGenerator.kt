package com.pokecatch.engine

import kotlin.random.Random

object IvGenerator {
    fun randomIvs(): IntArray {
        return IntArray(6) { Random.nextInt(32) }
    }

    fun randomGender(genderRate: Int): String {
        return when (genderRate) {
            -1 -> "Genderless"
            0 -> "Male"
            8 -> "Female"
            else -> {
                val femaleChance = genderRate / 8f
                if (Random.nextFloat() < femaleChance) "Female" else "Male"
            }
        }
    }

    fun isShiny(): Boolean {
        return Random.nextInt(4096) == 0
    }
}
