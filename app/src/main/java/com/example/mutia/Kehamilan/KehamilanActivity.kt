// LOKASI: package Kehamilan -> KehamilanActivity.kt
// FUNGSI: halaman Kalkulator Usia Kehamilan & HPL (pilih HPHT, tampilkan hasil perhitungan)
package com.example.mutia.Kehamilan

import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mutia.Jadwal.shapeBg
import com.example.mutia.R
import com.example.mutia.databinding.ActivityKehamilanBinding
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class KehamilanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKehamilanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityKehamilanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Kalkulator Kehamilan"
            subtitle = "MomCare"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setLogo(R.drawable.momcare_logo_toolbar)
            setDisplayUseLogoEnabled(true)
        }

        binding.btnPilihHpht.setOnClickListener { tampilkanDatePicker() }
        binding.btnUbahHpht.setOnClickListener { tampilkanDatePicker() }

        tampilkanData()
    }

    // Menampilkan keadaan kosong atau hasil, tergantung HPHT sudah tersimpan atau belum
    private fun tampilkanData() {
        val hpht = KehamilanHelper.bacaHpht(this)
        if (hpht == null) {
            binding.cardKosong.visibility = View.VISIBLE
            binding.layoutHasil.visibility = View.GONE
            return
        }
        binding.cardKosong.visibility = View.GONE
        binding.layoutHasil.visibility = View.VISIBLE

        val hasil = KehamilanHelper.hitung(hpht)

        // Kartu usia kehamilan + progres menuju 280 hari
        binding.tvUsia.text = "${hasil.minggu} minggu ${hasil.hari} hari"
        binding.tvTrimester.text = "Trimester ${hasil.trimester}"
        binding.tvTrimester.background = shapeBg(this, Color.parseColor("#FCE4EC"), 12f)
        binding.tvHpht.text = "HPHT: ${KehamilanHelper.formatTanggal(hpht)}"
        binding.progressKehamilan.max = KehamilanHelper.TOTAL_HARI
        binding.progressKehamilan.setProgressCompat(
            hasil.totalHari.coerceAtMost(KehamilanHelper.TOTAL_HARI), true
        )
        binding.tvProgress.text =
            "Hari ke-${hasil.totalHari} dari ${KehamilanHelper.TOTAL_HARI} hari (${hasil.persen}%)"

        // Kartu HPL + badge hitung mundur (merah jika sudah lewat HPL)
        binding.tvHpl.text = KehamilanHelper.formatTanggal(hasil.hpl)
        binding.tvHitungMundur.text = KehamilanHelper.teksHitungMundur(hasil.sisaHariKeHpl)
        val warnaBadge = if (hasil.sisaHariKeHpl < 0) "#C0392B" else "#8A4B5E"
        binding.tvHitungMundur.background = shapeBg(this, Color.parseColor(warnaBadge), 14f)

        // Kartu ukuran janin
        val janin = KehamilanHelper.perkembanganJanin(hasil.minggu)
        if (janin == null) {
            binding.tvEmojiJanin.text = "🌱"
            binding.tvBuah.text = "Kehamilan masih sangat awal"
            binding.tvUkuran.text = "Janin masih terlalu kecil untuk diukur"
        } else {
            binding.tvEmojiJanin.text = janin.emoji
            binding.tvBuah.text = "Sebesar ${janin.buah}"
            binding.tvUkuran.text = KehamilanHelper.teksUkuran(janin)
        }
        binding.tvEmojiJanin.background = shapeBg(this, Color.parseColor("#FCE4EC"), oval = true)

        // Kartu tips sesuai trimester
        binding.tvJudulTips.text = "💡 Tips Trimester ${hasil.trimester}"
        binding.tvTips.text = KehamilanHelper.tipsTrimester(hasil.trimester)
    }

    private fun tampilkanDatePicker() {
        // Batas pilihan: sekitar 301 hari yang lalu sampai hari ini (tanggal masa depan tidak boleh)
        val hariIniUtc = MaterialDatePicker.todayInUtcMilliseconds()
        val batasAwal = LocalDate.now().minusDays(301)
            .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

        val constraints = CalendarConstraints.Builder()
            .setStart(batasAwal)
            .setEnd(hariIniUtc)
            .setValidator(DateValidatorPointBackward.now())
            .build()

        // Tanggal awal di picker = HPHT tersimpan, atau hari ini
        val terpilih = KehamilanHelper.bacaHpht(this)
            ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
            ?: hariIniUtc

        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Pilih Tanggal HPHT")
            .setSelection(terpilih)
            .setCalendarConstraints(constraints)
            .build()

        picker.addOnPositiveButtonClickListener { millis ->
            // Hasil picker dalam milidetik UTC -> konversi di UTC agar tanggal tidak bergeser di WIB
            val hpht = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            KehamilanHelper.simpanHpht(this, hpht)
            tampilkanData()
            Snackbar.make(binding.main, "HPHT tersimpan", Snackbar.LENGTH_SHORT).show()
        }
        picker.show(supportFragmentManager, "HPHT_PICKER")
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
