package com.jhautomobile.taxinvoice.core

import com.jhautomobile.taxinvoice.data.AppPaths
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.security.MessageDigest

/**
 * First-launch activation gate. Only the SHA-256 hash of the valid code is shipped,
 * so the code cannot be recovered from the program files.
 *
 * To change the code: compute `echo -n "NEW_CODE" | shasum -a 256` and replace the hash.
 */
object Activation {

    // SHA-256 of "3005SH2026"
    private const val VALID_CODE_SHA256 =
        "a84275b955dbc48cc1f406cf47120da6c1ed3b5323c9690feda71920fdbc0701"

    const val MAX_ATTEMPTS = 5
    const val LOCKOUT_MS = 5 * 60 * 1000L // 5 minutes

    fun verify(code: String): Boolean = sha256(code.trim()) == VALID_CODE_SHA256

    private fun sha256(input: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}

@Serializable
private data class Prefs(
    val activated: Boolean = false,
    val attempts: Int = 0,
    val lockoutUntil: Long = 0L,
)

/** Persists activation state to <user home>/TaxInvoice/prefs.json */
class ActivationStore {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true; encodeDefaults = true }

    private fun read(): Prefs = runCatching {
        if (AppPaths.prefsFile.exists())
            json.decodeFromString(Prefs.serializer(), AppPaths.prefsFile.readText())
        else Prefs()
    }.getOrDefault(Prefs())

    private fun write(p: Prefs) {
        runCatching { AppPaths.prefsFile.writeText(json.encodeToString(Prefs.serializer(), p)) }
    }

    fun isActivated(): Boolean = read().activated
    fun lockoutUntil(): Long = read().lockoutUntil
    fun attempts(): Int = read().attempts

    fun setActivated() = write(Prefs(activated = true, attempts = 0, lockoutUntil = 0L))

    /** Records a wrong attempt; starts a lockout once MAX_ATTEMPTS is reached. */
    fun recordFailure() {
        val cur = read()
        val attempts = cur.attempts + 1
        if (attempts >= Activation.MAX_ATTEMPTS) {
            write(cur.copy(attempts = 0, lockoutUntil = System.currentTimeMillis() + Activation.LOCKOUT_MS))
        } else {
            write(cur.copy(attempts = attempts))
        }
    }
}
