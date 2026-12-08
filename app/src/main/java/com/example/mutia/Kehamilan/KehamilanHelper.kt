// LOKASI: package Kehamilan -> KehamilanHelper.kt
// FUNGSI: hitung usia kehamilan & HPL (Rumus Naegele), data ukuran janin per minggu,
//         tips per trimester, serta simpan/baca HPHT di SharedPreferences
package com.example.mutia.Kehamilan

import android.content.Context
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

// Hasil perhitungan dari tanggal HPHT
data class HasilKehamilan(
    val totalHari: Int,      // jumlah hari sejak HPHT
    val minggu: Int,
    val hari: Int,           // sisa hari (0-6)
    val trimester: Int,      // 1, 2, atau 3
    val persen: Int,         // progres menuju 280 hari (maks 100)
    val hpl: LocalDate,      // Hari Perkiraan Lahir
    val sisaHariKeHpl: Int   // positif = belum lahir, 0 = hari ini, negatif = sudah lewat
)

// Perkiraan ukuran janin (perbandingan dengan buah/sayur)
data class PerkembanganJanin(
    val minggu: Int,
    val buah: String,
    val emoji: String,
    val panjangCm: Double,
    val beratGram: Int
)

object KehamilanHelper {

    const val TOTAL_HARI = 280   // 40 minggu

    // SharedPreferences TERPISAH dari "user_pref" supaya HPHT tidak ikut terhapus saat logout
    private const val PREF_NAME = "kehamilan_pref"
    private const val KEY_HPHT = "hpht"

    private val formatSimpan = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)
    private val formatTampil = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("id", "ID"))

    // ===== Simpan & baca HPHT =====

    fun simpanHpht(context: Context, hpht: LocalDate) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HPHT, hpht.format(formatSimpan))
            .apply()
    }

    fun bacaHpht(context: Context): LocalDate? {
        val teks = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_HPHT, null) ?: return null
        return try {
            LocalDate.parse(teks, formatSimpan)
        } catch (e: Exception) {
            null
        }
    }

    // ===== Perhitungan =====

    fun hitung(hpht: LocalDate, hariIni: LocalDate = LocalDate.now()): HasilKehamilan {
        val totalHari = ChronoUnit.DAYS.between(hpht, hariIni).toInt().coerceAtLeast(0)
        val minggu = totalHari / 7
        val trimester = when {
            minggu <= 13 -> 1
            minggu <= 27 -> 2
            else -> 3
        }
        // Rumus Naegele: HPL = HPHT + 280 hari
        val hpl = hpht.plusDays(TOTAL_HARI.toLong())
        return HasilKehamilan(
            totalHari = totalHari,
            minggu = minggu,
            hari = totalHari % 7,
            trimester = trimester,
            persen = (totalHari.coerceAtMost(TOTAL_HARI) * 100) / TOTAL_HARI,
            hpl = hpl,
            sisaHariKeHpl = ChronoUnit.DAYS.between(hariIni, hpl).toInt()
        )
    }

    // Teks hitung mundur: "H-109", "Hari ini", atau "Lewat N hari"
    fun teksHitungMundur(sisaHari: Int): String = when {
        sisaHari > 0 -> "H-$sisaHari"
        sisaHari == 0 -> "Hari ini"
        else -> "Lewat ${-sisaHari} hari"
    }

    fun formatTanggal(tanggal: LocalDate): String = tanggal.format(formatTampil)

    // ===== Ukuran janin (perkiraan umum, panjang minggu 4-19 dari kepala ke bokong,
    //       minggu 20+ dari kepala ke tumit) =====

    private val dataJanin = listOf(
        PerkembanganJanin(4, "biji wijen", "🌱", 0.2, 0),
        PerkembanganJanin(5, "biji jeruk", "🍊", 0.3, 0),
        PerkembanganJanin(6, "kacang polong", "🌱", 0.6, 0),
        PerkembanganJanin(7, "buah ceri", "🍒", 1.0, 1),
        PerkembanganJanin(8, "buah raspberry", "🍓", 1.6, 1),
        PerkembanganJanin(9, "buah anggur", "🍇", 2.3, 2),
        PerkembanganJanin(10, "buah kurma", "🌰", 3.1, 4),
        PerkembanganJanin(11, "jeruk nipis", "🍋", 4.1, 7),
        PerkembanganJanin(12, "buah plum", "🍑", 5.4, 14),
        PerkembanganJanin(13, "lemon", "🍋", 7.4, 23),
        PerkembanganJanin(14, "buah persik", "🍑", 8.7, 43),
        PerkembanganJanin(15, "apel", "🍎", 10.1, 70),
        PerkembanganJanin(16, "alpukat", "🥑", 11.6, 100),
        PerkembanganJanin(17, "buah pir", "🍐", 13.0, 140),
        PerkembanganJanin(18, "ubi jalar", "🍠", 14.2, 190),
        PerkembanganJanin(19, "tomat besar", "🍅", 15.3, 240),
        PerkembanganJanin(20, "pisang", "🍌", 25.6, 300),
        PerkembanganJanin(21, "wortel", "🥕", 26.7, 360),
        PerkembanganJanin(22, "jagung", "🌽", 27.8, 430),
        PerkembanganJanin(23, "terong", "🍆", 28.9, 501),
        PerkembanganJanin(24, "brokoli", "🥦", 30.0, 600),
        PerkembanganJanin(25, "selada", "🥬", 34.6, 660),
        PerkembanganJanin(26, "kubis", "🥬", 35.6, 760),
        PerkembanganJanin(27, "kembang kol", "🥦", 36.6, 875),
        PerkembanganJanin(28, "terong besar", "🍆", 37.6, 1005),
        PerkembanganJanin(29, "labu kecil", "🎃", 38.6, 1153),
        PerkembanganJanin(30, "kubis besar", "🥬", 39.9, 1319),
        PerkembanganJanin(31, "kelapa", "🥥", 41.1, 1502),
        PerkembanganJanin(32, "nanas kecil", "🍍", 42.4, 1702),
        PerkembanganJanin(33, "nanas", "🍍", 43.7, 1918),
        PerkembanganJanin(34, "melon", "🍈", 45.0, 2146),
        PerkembanganJanin(35, "melon madu", "🍈", 46.2, 2383),
        PerkembanganJanin(36, "selada besar", "🥬", 47.4, 2622),
        PerkembanganJanin(37, "labu", "🎃", 48.6, 2859),
        PerkembanganJanin(38, "semangka kecil", "🍉", 49.8, 3083),
        PerkembanganJanin(39, "semangka", "🍉", 50.7, 3288),
        PerkembanganJanin(40, "labu besar", "🎃", 51.2, 3462)
    )

    // null jika minggu < 4 (kehamilan masih sangat awal); minggu > 40 memakai data minggu 40
    fun perkembanganJanin(minggu: Int): PerkembanganJanin? {
        if (minggu < 4) return null
        val m = minggu.coerceAtMost(40)
        return dataJanin.firstOrNull { it.minggu == m }
    }

    // Contoh: "±11,6 cm, ±100 gram" / "±37,6 cm, ±1,0 kg"
    fun teksUkuran(janin: PerkembanganJanin): String {
        val id = Locale("id", "ID")
        val panjang = String.format(id, "±%.1f cm", janin.panjangCm)
        val berat = when {
            janin.beratGram < 1 -> "<1 gram"
            janin.beratGram >= 1000 -> String.format(id, "±%.1f kg", janin.beratGram / 1000.0)
            else -> "±${janin.beratGram} gram"
        }
        return "$panjang, $berat"
    }

    // ===== Tips per trimester =====

    fun tipsTrimester(trimester: Int): String = when (trimester) {
        1 -> "Di trimester pertama, organ penting janin mulai terbentuk. Konsumsi asam folat " +
                "setiap hari, makan dalam porsi kecil tapi sering untuk mengurangi mual, cukupi " +
                "minum air putih, dan istirahat yang cukup. Hindari rokok, alkohol, serta obat " +
                "tanpa resep, dan segera lakukan pemeriksaan kehamilan pertama ke bidan atau dokter."
        2 -> "Trimester kedua biasanya terasa lebih nyaman dan nafsu makan mulai kembali. " +
                "Perbanyak makanan kaya zat besi, kalsium, dan protein, minum tablet tambah darah " +
                "sesuai anjuran, serta lakukan olahraga ringan seperti jalan santai atau senam " +
                "hamil. Mulailah memperhatikan gerakan janin dan rutin kontrol setiap bulan."
        else -> "Di trimester ketiga, janin tumbuh pesat dan persiapan persalinan dimulai. " +
                "Pantau gerakan janin setiap hari, tidur miring ke kiri agar aliran darah lancar, " +
                "dan siapkan perlengkapan persalinan. Kenali tanda bahaya seperti perdarahan, " +
                "ketuban pecah, bengkak berlebihan, atau sakit kepala hebat, dan segera hubungi " +
                "bidan atau dokter bila mengalaminya."
    }
}
