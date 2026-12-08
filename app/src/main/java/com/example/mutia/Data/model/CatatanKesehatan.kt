package com.example.mutia.Data.model

import android.graphics.Color
import com.google.gson.annotations.SerializedName

data class CatatanKesehatan(
    val id: Long,
    val jenis: String,
    val nilai: String,
    val tanggal: String,
    val jam: String,
    val keterangan: String,
    @SerializedName("create_at")
    val createAt: String? = null
)

// Label status + warnanya (dipakai di kartu vital & riwayat)
data class StatusKesehatan(
    val teks: String,
    val warnaTeks: Int,
    val warnaLatar: Int
)

object JenisKesehatan {
    const val BERAT = "Berat Badan"
    const val TEKANAN = "Tekanan Darah"
    const val NADI = "Denyut Nadi"
    const val SUHU = "Suhu Tubuh"
    const val PEMERIKSAAN = "Pemeriksaan Rutin"

    val semua = listOf(BERAT, TEKANAN, NADI, SUHU, PEMERIKSAAN)

    fun satuan(jenis: String): String = when (jenis) {
        BERAT -> "kg"
        TEKANAN -> "mmHg"
        NADI -> "bpm"
        SUHU -> "°C"
        else -> ""
    }

    // Nilai disimpan tanpa satuan (mis. "62.5"); satuan ditambahkan saat ditampilkan.
    // Jika data lama sudah berisi satuan, satuan tidak ditambahkan lagi.
    fun nilaiLengkap(jenis: String, nilai: String): String {
        val s = satuan(jenis)
        return if (s.isEmpty() || nilai.endsWith(s, ignoreCase = true)) nilai.trim()
        else "$nilai $s".trim()
    }

    // Petunjuk isian nilai pada form
    fun contohNilai(jenis: String): String = when (jenis) {
        BERAT -> "Berat (kg), contoh: 62.5"
        TEKANAN -> "Tekanan (mmHg), contoh: 120/80"
        NADI -> "Denyut nadi (bpm), contoh: 80"
        SUHU -> "Suhu (°C), contoh: 36.5"
        else -> "Hasil, contoh: Hasil Baik"
    }

    // Mengubah "62,5" -> "62.5" dan memastikan format nilai benar; null jika tidak valid
    fun normalisasiNilai(jenis: String, input: String): String? {
        val nilai = input.trim().replace(',', '.')
        return when (jenis) {
            BERAT, SUHU -> nilai.toDoubleOrNull()?.let { nilai }
            NADI -> nilai.toIntOrNull()?.let { nilai }
            TEKANAN -> if (Regex("^\\d{2,3}/\\d{2,3}$").matches(nilai)) nilai else null
            else -> nilai.ifEmpty { null }
        }
    }

    private val NORMAL_TEKS = Color.parseColor("#1B8A3E")
    private val NORMAL_LATAR = Color.parseColor("#DFF5E5")
    private val WASPADA_TEKS = Color.parseColor("#C0392B")
    private val WASPADA_LATAR = Color.parseColor("#FDE2E1")
    private val NETRAL_TEKS = Color.parseColor("#827780")
    private val NETRAL_LATAR = Color.parseColor("#F1ECEF")

    private fun normal(teks: String) = StatusKesehatan(teks, NORMAL_TEKS, NORMAL_LATAR)
    private fun waspada(teks: String) = StatusKesehatan(teks, WASPADA_TEKS, WASPADA_LATAR)
    private fun netral(teks: String) = StatusKesehatan(teks, NETRAL_TEKS, NETRAL_LATAR)

    val BELUM_ADA_DATA = netral("Belum ada data")

    // Menghitung status dari nilai. "sebelumnya" = catatan jenis yang sama sebelum ini (untuk selisih berat badan)
    fun status(catatan: CatatanKesehatan, sebelumnya: CatatanKesehatan? = null): StatusKesehatan {
        val nilai = catatan.nilai.replace(',', '.').filter { it.isDigit() || it == '.' || it == '/' }
        return when (catatan.jenis) {
            BERAT -> {
                val sekarang = nilai.toDoubleOrNull()
                val lalu = sebelumnya?.nilai?.replace(',', '.')?.filter { it.isDigit() || it == '.' }?.toDoubleOrNull()
                if (sekarang != null && lalu != null) {
                    val selisih = sekarang - lalu
                    normal(String.format(java.util.Locale.US, "%+.1f kg", selisih))
                } else normal("Tercatat")
            }
            TEKANAN -> {
                val bagian = nilai.split("/").mapNotNull { it.toIntOrNull() }
                if (bagian.size != 2) netral("Tercatat")
                else {
                    val (sistolik, diastolik) = bagian
                    when {
                        sistolik >= 140 || diastolik >= 90 -> waspada("Tinggi")
                        sistolik < 90 || diastolik < 60 -> waspada("Rendah")
                        else -> normal("Normal")
                    }
                }
            }
            NADI -> {
                val n = nilai.toIntOrNull()
                when {
                    n == null -> netral("Tercatat")
                    n > 100 -> waspada("Tinggi")
                    n < 60 -> waspada("Rendah")
                    else -> normal("Stabil")
                }
            }
            SUHU -> {
                val n = nilai.toDoubleOrNull()
                when {
                    n == null -> netral("Tercatat")
                    n > 37.5 -> waspada("Demam")
                    n < 36.0 -> waspada("Rendah")
                    else -> normal("Aman")
                }
            }
            PEMERIKSAAN -> normal("Selesai")
            else -> netral("Tercatat")
        }
    }
}
