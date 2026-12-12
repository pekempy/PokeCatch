package com.pokecatch.util

import com.pokecatch.data.model.CaughtPokemon
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object HashUtil {
    private const val SECRET = "Pkc@2024#s3cr3t!h@sh-k3y&v3rif1c@t10n"

    fun hashFor(c: CaughtPokemon): String {
        val data = "${c.speciesId}|${c.dexNumber}|${c.nameEn}|${c.caughtAt}|" +
                   "${c.ivHp}|${c.ivAtk}|${c.ivDef}|${c.ivSatk}|${c.ivSdef}|${c.ivSpd}|" +
                   "${c.isShiny}|${c.gender}"
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(SECRET.toByteArray(), "HmacSHA256"))
        return mac.doFinal(data.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    fun verify(c: CaughtPokemon, hash: String): Boolean = hashFor(c) == hash
}
