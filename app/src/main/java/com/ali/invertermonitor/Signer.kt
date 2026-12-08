package com.ali.invertermonitor

import java.security.MessageDigest

/**
 * Request signing used by the i.Solar cloud (www.tumcapp.com/app), as found in
 * the official i.Solar app v2.50 (common/API/ajax_fc.js):
 *
 *   query = "k1=v1&k2=v2..."   (raw values, not URL-encoded; arrays joined with ",")
 *   s     = sha256( sum of the UTF-16 char codes of query, as a decimal string )
 *   vrt   = sha256( vrtKey + last8(s) + first8(s) )
 *
 * Every request sends headers `token` and `vrt`. Both token and vrtKey come back
 * from the login call; before login they are empty strings.
 * Passwords are sent as lowercase hex MD5.
 */
object Signer {
    fun md5(text: String): String = hex(MessageDigest.getInstance("MD5").digest(text.toByteArray()))

    fun sha256(text: String): String = hex(MessageDigest.getInstance("SHA-256").digest(text.toByteArray()))

    fun rawQuery(params: Map<String, String>): String =
        params.entries.joinToString("&") { "${it.key}=${it.value}" }

    fun vrt(params: Map<String, String>, vrtKey: String): String {
        val query = rawQuery(params)
        val sum = query.sumOf { it.code }
        val s = sha256(sum.toString())
        return sha256(vrtKey + s.takeLast(8) + s.take(8))
    }

    private fun hex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }
}
