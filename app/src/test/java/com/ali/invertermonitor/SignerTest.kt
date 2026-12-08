package com.ali.invertermonitor

import org.junit.Assert.assertEquals
import org.junit.Test

class SignerTest {
    // Expected values computed independently (Python hashlib) from the
    // algorithm in the i.Solar app's ajax_fc.js.
    @Test
    fun loginSignatureBeforeLogin() {
        val params = linkedMapOf(
            "username" to "zz_test_nonexistent_8812",
            "password" to Signer.md5("x"),
        )
        assertEquals("9dd4e461268c8034f5c8564e155c67a6", Signer.md5("x"))
        assertEquals(
            "8ba9caa7b086af853ffc800566d408f44982e2dee5450e97e002856cbac194d7",
            Signer.vrt(params, ""),
        )
    }

    @Test
    fun emptyParamsSumIsZero() {
        val s = Signer.sha256("0")
        assertEquals(Signer.sha256("k" + s.takeLast(8) + s.take(8)), Signer.vrt(emptyMap(), "k"))
    }
}
