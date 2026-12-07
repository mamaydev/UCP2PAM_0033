package com.mamay.ternakku

import org.junit.Assert.assertTrue
import org.junit.Test

class KonfigurasiTest {
    @Test
    fun baseUrlTidakKosongDanBerakhirDenganSlash() {
        assertTrue(BuildConfig.TERNAK_API_BASE_URL.isNotBlank())
        assertTrue(BuildConfig.TERNAK_API_BASE_URL.endsWith("/"))
    }
}
