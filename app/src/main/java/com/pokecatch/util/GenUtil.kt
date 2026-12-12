package com.pokecatch.util

object GenUtil {
    fun genOf(dex: Int): Int = when {
        dex in 1..151    -> 1
        dex in 152..251  -> 2
        dex in 252..386  -> 3
        dex in 387..493  -> 4
        dex in 494..649  -> 5
        dex in 650..721  -> 6
        dex in 722..809  -> 7
        dex in 810..905  -> 8
        dex in 906..1025 -> 9
        else             -> -1 // forms inherit from base; treat as always enabled
    }

    val GEN_LABELS = mapOf(
        1 to "Gen I · Kanto",
        2 to "Gen II · Johto",
        3 to "Gen III · Hoenn",
        4 to "Gen IV · Sinnoh",
        5 to "Gen V · Unova",
        6 to "Gen VI · Kalos",
        7 to "Gen VII · Alola",
        8 to "Gen VIII · Galar",
        9 to "Gen IX · Paldea",
    )

    fun defaultEnabledGens(): Set<String> = (1..9).map(Int::toString).toSet()

    fun isEnabled(dex: Int, enabled: Set<String>): Boolean {
        val g = genOf(dex)
        return g < 0 || g.toString() in enabled
    }
}
