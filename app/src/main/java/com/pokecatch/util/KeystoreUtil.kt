package com.pokecatch.util

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

/**
 * Device-bound ECDSA signing via Android Keystore.
 *
 * The private key is generated once and stored in the hardware security module
 * (or software keystore on devices without a HSM). It is NEVER exportable —
 * there is no secret in the APK to extract. Signatures created on one device
 * cannot be forged on another, making JSON edits cryptographically detectable.
 */
object KeystoreUtil {

    private const val KEY_ALIAS  = "pokecatch_collection_key"
    private const val PROVIDER   = "AndroidKeyStore"
    private const val ALGORITHM  = "SHA256withECDSA"

    private fun ensureKey() {
        val ks = KeyStore.getInstance(PROVIDER).apply { load(null) }
        if (ks.containsAlias(KEY_ALIAS)) return
        KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, PROVIDER).apply {
            initialize(
                KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY,
                )
                    .setDigests(KeyProperties.DIGEST_SHA256)
                    .build()
            )
            generateKeyPair()
        }
    }

    /** Raw DER-encoded public key bytes — safe to embed in export JSON. */
    fun publicKeyBytes(): ByteArray {
        ensureKey()
        val ks = KeyStore.getInstance(PROVIDER).apply { load(null) }
        return ks.getCertificate(KEY_ALIAS).publicKey.encoded
    }

    /** Base64 of publicKeyBytes() — convenience for JSON. */
    fun publicKeyB64(): String = Base64.encodeToString(publicKeyBytes(), Base64.NO_WRAP)

    /** Sign [data] with the device-bound private key. Returns raw signature bytes. */
    fun sign(data: String): ByteArray {
        ensureKey()
        val ks    = KeyStore.getInstance(PROVIDER).apply { load(null) }
        val entry = ks.getEntry(KEY_ALIAS, null) as KeyStore.PrivateKeyEntry
        return Signature.getInstance(ALGORITHM).apply {
            initSign(entry.privateKey)
            update(data.toByteArray())
        }.sign()
    }

    /**
     * Verify [data] was signed by the key whose public bytes are [publicKeyBytes].
     * Returns false on any error (tampered data, wrong key, corrupt signature).
     */
    fun verify(data: String, signatureBytes: ByteArray, publicKeyBytes: ByteArray): Boolean = try {
        val pub = KeyFactory.getInstance("EC")
            .generatePublic(X509EncodedKeySpec(publicKeyBytes))
        Signature.getInstance(ALGORITHM).apply {
            initVerify(pub)
            update(data.toByteArray())
        }.verify(signatureBytes)
    } catch (_: Exception) { false }
}
