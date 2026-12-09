package com.example.ternakcatat.viewmodel

import com.example.ternakcatat.backend.Pakan
import com.example.ternakcatat.backend.Penjualan
import com.example.ternakcatat.backend.Produksi

/**
 * Bulan ditulis sebagai teks "yyyy-MM" (contoh: "2026-12"), sama dengan
 * 7 karakter pertama tanggal di database ("2026-12-05"), jadi pencocokan
 * cukup dengan membandingkan awal teks tanggal.
 */
object BulanUtil {
    private val namaBulan = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )
    private val namaBulanSingkat = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    private fun pecah(bulan: String): Pair<Int, Int>? {
        val bagian = bulan.trim().split("-")
        if (bagian.size != 2) return null
        val tahun = bagian[0].toIntOrNull() ?: return null
        val bln = bagian[1].toIntOrNull() ?: return null
        return if (bln in 1..12) tahun to bln else null
    }

    /** Geser bulan sebanyak [delta] (negatif = mundur). "2026-01" + (-1) -> "2025-12". */
    fun geser(bulan: String, delta: Int): String {
        val (tahun, bln) = pecah(bulan) ?: return bulan
        val total = tahun * 12 + (bln - 1) + delta
        val bulanBaru = (total % 12 + 1).toString().padStart(2, '0')
        return "${total / 12}-$bulanBaru"
    }

    /** "2026-12" -> "Desember 2026". */
    fun tampil(bulan: String): String {
        val (tahun, bln) = pecah(bulan) ?: return bulan
        return "${namaBulan[bln - 1]} $tahun"
    }

    /** "2026-12" -> "Des". */
    fun tampilSingkat(bulan: String): String {
        val (_, bln) = pecah(bulan) ?: return bulan
        return namaBulanSingkat[bln - 1]
    }

    /** true jika [tanggal] ("yyyy-MM-dd") jatuh di [bulan] ("yyyy-MM"). */
    fun termasuk(tanggal: String, bulan: String): Boolean =
        tanggal.trim().startsWith("$bulan-")
}

/** Satu baris rincian, contoh: "Susu Murni" -> Rp 1.500.000 dari 3 transaksi. */
data class RincianLaporan(
    val nama: String,
    val nilai: Double,
    val jumlahCatatan: Int,
    val keterangan: String = ""
)

/** Ringkasan satu bulan untuk grafik tren. */
data class RekapBulan(
    val bulan: String,
    val pemasukan: Double,
    val pengeluaran: Double
) {
    val laba: Double get() = pemasukan - pengeluaran
}

data class LaporanKeuangan(
    val bulan: String,
    val totalPemasukan: Double = 0.0,
    val jumlahTransaksi: Int = 0,
    val totalPengeluaranPakan: Double = 0.0,
    val jumlahPembelianPakan: Int = 0,
    val rincianPenjualan: List<RincianLaporan> = emptyList(),
    val rincianPakan: List<RincianLaporan> = emptyList(),
    val rincianProduksi: List<RincianLaporan> = emptyList(),
    /** 6 bulan sampai dengan [bulan], urut dari yang paling lama. */
    val tren: List<RekapBulan> = emptyList()
) {
    val labaRugi: Double get() = totalPemasukan - totalPengeluaranPakan
}

object HitungLaporan {

    /** Biaya satu pembelian pakan = stok dibeli (kg) x harga per kg. */
    fun biayaPakan(pakan: Pakan): Double = pakan.stokKg * pakan.hargaPerKg

    fun hitung(
        bulan: String,
        listPakan: List<Pakan>,
        listProduksi: List<Produksi>,
        listPenjualan: List<Penjualan>,
        jumlahBulanTren: Int = 6
    ): LaporanKeuangan {
        val jualBulanIni = listPenjualan.filter { BulanUtil.termasuk(it.tanggal, bulan) }
        val pakanBulanIni = listPakan.filter { BulanUtil.termasuk(it.tanggal, bulan) }
        val produksiBulanIni = listProduksi.filter { BulanUtil.termasuk(it.tanggal, bulan) }

        val rincianPenjualan = jualBulanIni
            .groupBy { it.itemDijual.trim() }
            .map { (nama, list) -> RincianLaporan(nama, list.sumOf { it.totalHarga }, list.size) }
            .sortedByDescending { it.nilai }

        val rincianPakan = pakanBulanIni
            .groupBy { it.namaPakan.trim() }
            .map { (nama, list) ->
                RincianLaporan(
                    nama = nama,
                    nilai = list.sumOf { biayaPakan(it) },
                    jumlahCatatan = list.size,
                    keterangan = "${formatJumlah(list.sumOf { it.stokKg })} kg"
                )
            }
            .sortedByDescending { it.nilai }

        // Produksi dijumlah per jenis + satuan, supaya "Liter" dan "Kg" tidak tercampur
        val rincianProduksi = produksiBulanIni
            .groupBy { it.jenisProduk.trim() to it.satuan.trim() }
            .map { (kunci, list) ->
                RincianLaporan(
                    nama = kunci.first,
                    nilai = list.sumOf { it.jumlah },
                    jumlahCatatan = list.size,
                    keterangan = kunci.second
                )
            }
            .sortedByDescending { it.nilai }

        val tren = ((jumlahBulanTren - 1) downTo 0).map { mundur ->
            val b = BulanUtil.geser(bulan, -mundur)
            RekapBulan(
                bulan = b,
                pemasukan = listPenjualan.filter { BulanUtil.termasuk(it.tanggal, b) }.sumOf { it.totalHarga },
                pengeluaran = listPakan.filter { BulanUtil.termasuk(it.tanggal, b) }.sumOf { biayaPakan(it) }
            )
        }

        return LaporanKeuangan(
            bulan = bulan,
            totalPemasukan = jualBulanIni.sumOf { it.totalHarga },
            jumlahTransaksi = jualBulanIni.size,
            totalPengeluaranPakan = pakanBulanIni.sumOf { biayaPakan(it) },
            jumlahPembelianPakan = pakanBulanIni.size,
            rincianPenjualan = rincianPenjualan,
            rincianPakan = rincianPakan,
            rincianProduksi = rincianProduksi,
            tren = tren
        )
    }

    /** 12.0 -> "12", 2.5 -> "2.5" (dipakai untuk menampilkan jumlah & mengisi form edit). */
    fun formatJumlah(angka: Double): String =
        if (angka % 1.0 == 0.0) angka.toLong().toString() else angka.toString()
}
