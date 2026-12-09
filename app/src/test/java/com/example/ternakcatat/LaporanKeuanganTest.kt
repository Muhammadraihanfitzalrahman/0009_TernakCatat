package com.example.ternakcatat

import com.example.ternakcatat.backend.Pakan
import com.example.ternakcatat.backend.Penjualan
import com.example.ternakcatat.backend.Produksi
import com.example.ternakcatat.viewmodel.BulanUtil
import com.example.ternakcatat.viewmodel.HitungLaporan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LaporanKeuanganTest {

    private val pakan = listOf(
        Pakan(namaPakan = "Konsentrat A", jenisPakan = "Konsentrat", stokKg = 10.0, hargaPerKg = 5000.0, tanggal = "2026-12-01"),
        Pakan(namaPakan = "Konsentrat A", jenisPakan = "Konsentrat", stokKg = 5.0, hargaPerKg = 5000.0, tanggal = "2026-12-10"),
        Pakan(namaPakan = "Rumput Gajah", jenisPakan = "Hijauan", stokKg = 100.0, hargaPerKg = 500.0, tanggal = "2026-12-03"),
        Pakan(namaPakan = "Rumput Gajah", jenisPakan = "Hijauan", stokKg = 50.0, hargaPerKg = 500.0, tanggal = "2026-11-20")
    )
    private val penjualan = listOf(
        Penjualan(itemDijual = "Susu Murni", jumlahItem = 20.0, totalHarga = 200000.0, pembeli = "Koperasi", tanggal = "2026-12-02"),
        Penjualan(itemDijual = "Susu Murni", jumlahItem = 10.0, totalHarga = 100000.0, pembeli = "Umum", tanggal = "2026-12-05"),
        Penjualan(itemDijual = "Kambing", jumlahItem = 1.0, totalHarga = 2500000.0, pembeli = "Pak Budi", tanggal = "2026-12-07"),
        Penjualan(itemDijual = "Susu Murni", jumlahItem = 5.0, totalHarga = 50000.0, pembeli = "Umum", tanggal = "2026-07-15")
    )
    private val produksi = listOf(
        Produksi(jenisProduk = "Susu Murni", jumlah = 12.5, satuan = "Liter", tanggal = "2026-12-01", keterangan = "Kandang 1"),
        Produksi(jenisProduk = "Susu Murni", jumlah = 7.5, satuan = "Liter", tanggal = "2026-12-02", keterangan = "Kandang 2"),
        Produksi(jenisProduk = "Telur", jumlah = 30.0, satuan = "Butir", tanggal = "2026-12-02", keterangan = "")
    )

    @Test
    fun geserBulan() {
        assertEquals("2026-11", BulanUtil.geser("2026-12", -1))
        assertEquals("2027-01", BulanUtil.geser("2026-12", 1))
        assertEquals("2025-12", BulanUtil.geser("2026-01", -1))
        assertEquals("2026-07", BulanUtil.geser("2026-12", -5))
    }

    @Test
    fun tampilanBulan() {
        assertEquals("Desember 2026", BulanUtil.tampil("2026-12"))
        assertEquals("Jan", BulanUtil.tampilSingkat("2027-01"))
        assertTrue(BulanUtil.termasuk("2026-12-05", "2026-12"))
        assertFalse(BulanUtil.termasuk("2026-11-30", "2026-12"))
        assertFalse(BulanUtil.termasuk("Hari ini", "2026-12"))
    }

    @Test
    fun totalDanLabaRugi() {
        val laporan = HitungLaporan.hitung("2026-12", pakan, produksi, penjualan)

        assertEquals(2800000.0, laporan.totalPemasukan, 0.001)
        assertEquals(3, laporan.jumlahTransaksi)
        // 10x5000 + 5x5000 + 100x500 = 125.000 (pembelian November tidak ikut)
        assertEquals(125000.0, laporan.totalPengeluaranPakan, 0.001)
        assertEquals(3, laporan.jumlahPembelianPakan)
        assertEquals(2675000.0, laporan.labaRugi, 0.001)
    }

    @Test
    fun rincianDikelompokkan() {
        val laporan = HitungLaporan.hitung("2026-12", pakan, produksi, penjualan)

        // Urut dari nilai terbesar
        assertEquals("Kambing", laporan.rincianPenjualan[0].nama)
        assertEquals("Susu Murni", laporan.rincianPenjualan[1].nama)
        assertEquals(300000.0, laporan.rincianPenjualan[1].nilai, 0.001)
        assertEquals(2, laporan.rincianPenjualan[1].jumlahCatatan)

        assertEquals("Konsentrat A", laporan.rincianPakan[0].nama)
        assertEquals("15 kg", laporan.rincianPakan[0].keterangan)

        val susu = laporan.rincianProduksi.first { it.nama == "Susu Murni" }
        assertEquals(20.0, susu.nilai, 0.001)
        assertEquals("Liter", susu.keterangan)
    }

    @Test
    fun trenEnamBulan() {
        val laporan = HitungLaporan.hitung("2026-12", pakan, produksi, penjualan)

        assertEquals(listOf("2026-07", "2026-08", "2026-09", "2026-10", "2026-11", "2026-12"), laporan.tren.map { it.bulan })
        assertEquals(50000.0, laporan.tren.first().pemasukan, 0.001)
        assertEquals(25000.0, laporan.tren[4].pengeluaran, 0.001)
        assertEquals(-25000.0, laporan.tren[4].laba, 0.001)
    }

    @Test
    fun bulanKosongRugiNol() {
        val laporan = HitungLaporan.hitung("2025-01", pakan, produksi, penjualan)
        assertEquals(0.0, laporan.labaRugi, 0.001)
        assertTrue(laporan.rincianPenjualan.isEmpty())
    }

    @Test
    fun formatJumlah() {
        assertEquals("12", HitungLaporan.formatJumlah(12.0))
        assertEquals("2.5", HitungLaporan.formatJumlah(2.5))
    }
}
