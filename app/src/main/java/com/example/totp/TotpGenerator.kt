package com.example.totp

import java.net.URLDecoder
import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class OtpAuthUriData(
    val type: String = "TOTP",
    val issuer: String = "",
    val accountName: String = "",
    val secret: String = "",
    val algorithm: String = "SHA1",
    val digits: Int = 6,
    val period: Int = 30,
    val counter: Long = 0
)

object TotpGenerator {

    /**
     * Generates a TOTP code for a given secret and timestamp.
     */
    fun generateTotp(
        secretBase32: String,
        timeSeconds: Long = System.currentTimeMillis() / 1000L,
        period: Int = 30,
        digits: Int = 6,
        algorithm: String = "SHA1"
    ): String {
        if (secretBase32.isBlank()) return "000000"
        val counter = timeSeconds / period.coerceAtLeast(1)
        return generateHotp(secretBase32, counter, digits, algorithm)
    }

    /**
     * Generates an HOTP code for a given counter.
     */
    fun generateHotp(
        secretBase32: String,
        counter: Long,
        digits: Int = 6,
        algorithm: String = "SHA1"
    ): String {
        val keyBytes = decodeBase32(secretBase32)
        if (keyBytes.isEmpty()) return "000000".take(digits)

        val macAlgorithm = when (algorithm.uppercase()) {
            "SHA256" -> "HmacSHA256"
            "SHA512" -> "HmacSHA512"
            else -> "HmacSHA1"
        }

        return try {
            val buffer = ByteBuffer.allocate(8)
            buffer.putLong(counter)
            val msg = buffer.array()

            val mac = Mac.getInstance(macAlgorithm)
            val keySpec = SecretKeySpec(keyBytes, macAlgorithm)
            mac.init(keySpec)
            val hash = mac.doFinal(msg)

            val offset = (hash[hash.size - 1].toInt() and 0x0f)
            val binary = ((hash[offset].toInt() and 0x7f) shl 24) or
                    ((hash[offset + 1].toInt() and 0xff) shl 16) or
                    ((hash[offset + 2].toInt() and 0xff) shl 8) or
                    (hash[offset + 3].toInt() and 0xff)

            val modulo = Math.pow(10.0, digits.toDouble()).toInt()
            val otp = binary % modulo
            otp.toString().padStart(digits, '0')
        } catch (e: Exception) {
            "000000".take(digits)
        }
    }

    /**
     * Base32 decoder implementation for 2FA secrets.
     */
    fun decodeBase32(base32Str: String): ByteArray {
        val cleanInput = base32Str.replace(" ", "").replace("-", "").uppercase().trimEnd('=')
        if (cleanInput.isEmpty()) return byteArrayOf()

        val base32Chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
        var buffer = 0
        var bitsLeft = 0
        val result = mutableListOf<Byte>()

        for (ch in cleanInput) {
            val value = base32Chars.indexOf(ch)
            if (value < 0) continue // Skip invalid characters

            buffer = (buffer shl 5) or value
            bitsLeft += 5

            if (bitsLeft >= 8) {
                bitsLeft -= 8
                result.add(((buffer shr bitsLeft) and 0xFF).toByte())
            }
        }
        return result.toByteArray()
    }

    /**
     * Calculates remaining seconds in current TOTP window.
     */
    fun getRemainingSeconds(period: Int = 30): Int {
        val now = System.currentTimeMillis() / 1000L
        val rem = period - (now % period).toInt()
        return if (rem <= 0) period else rem
    }

    /**
     * Calculates progress fraction (1.0 -> 0.0) for current period window.
     */
    fun getProgressFraction(period: Int = 30): Float {
        val remaining = getRemainingSeconds(period)
        return remaining.toFloat() / period.coerceAtLeast(1)
    }

    /**
     * Parses an otpauth:// URL string into OtpAuthUriData.
     */
    fun parseOtpAuthUri(uriString: String): OtpAuthUriData? {
        if (!uriString.startsWith("otpauth://", ignoreCase = true)) return null

        try {
            val withoutScheme = uriString.substring("otpauth://".length)
            val typeEnd = withoutScheme.indexOf('/')
            if (typeEnd < 0) return null

            val type = withoutScheme.substring(0, typeEnd).uppercase()
            val rest = withoutScheme.substring(typeEnd + 1)

            val queryIndex = rest.indexOf('?')
            val labelEncoded = if (queryIndex >= 0) rest.substring(0, queryIndex) else rest
            val queryString = if (queryIndex >= 0) rest.substring(queryIndex + 1) else ""

            val label = URLDecoder.decode(labelEncoded, "UTF-8")
            var issuerFromLabel = ""
            var accountName = label

            if (label.contains(':')) {
                val parts = label.split(':', limit = 2)
                issuerFromLabel = parts[0].trim()
                accountName = parts[1].trim()
            }

            var secret = ""
            var issuerFromParam = ""
            var algorithm = "SHA1"
            var digits = 6
            var period = 30
            var counter = 0L

            if (queryString.isNotBlank()) {
                val params = queryString.split('&')
                for (param in params) {
                    val pair = param.split('=', limit = 2)
                    if (pair.size == 2) {
                        val key = URLDecoder.decode(pair[0], "UTF-8").lowercase()
                        val value = URLDecoder.decode(pair[1], "UTF-8")
                        when (key) {
                            "secret" -> secret = value
                            "issuer" -> issuerFromParam = value
                            "algorithm" -> algorithm = value.uppercase()
                            "digits" -> digits = value.toIntOrNull() ?: 6
                            "period" -> period = value.toIntOrNull() ?: 30
                            "counter" -> counter = value.toLongOrNull() ?: 0L
                        }
                    }
                }
            }

            val finalIssuer = issuerFromParam.ifBlank { issuerFromLabel.ifBlank { "Account" } }

            return OtpAuthUriData(
                type = if (type == "HOTP") "HOTP" else "TOTP",
                issuer = finalIssuer,
                accountName = accountName,
                secret = secret,
                algorithm = algorithm,
                digits = digits,
                period = period,
                counter = counter
            )
        } catch (e: Exception) {
            return null
        }
    }
}
