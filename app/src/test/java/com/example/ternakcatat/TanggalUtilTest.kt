package com.example.ternakcatat

import com.example.ternakcatat.backend.TanggalUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TanggalUtilTest {
    @Test
    fun validasiFormat() {
        assertTrue(TanggalUtil.isValid("2026-12-05"))
        assertFalse(TanggalUtil.isValid("Hari ini"))
        assertFalse(TanggalUtil.isValid("2026-13-01"))
        assertFalse(TanggalUtil.isValid("2026-2-1"))
    }

    @Test
    fun bulanIni() {
        assertTrue(TanggalUtil.isBulanIni(TanggalUtil.hariIni()))
        assertFalse(TanggalUtil.isBulanIni("1999-01-01"))
        assertFalse(TanggalUtil.isBulanIni("Hari ini"))
    }

    @Test
    fun tampilan() {
        assertEquals("5 Des 2026", TanggalUtil.tampil("2026-12-05"))
        assertEquals("Sab", TanggalUtil.namaHariSingkat("2026-12-05"))
        assertEquals("Hari ini", TanggalUtil.tampil("Hari ini"))
    }
}
