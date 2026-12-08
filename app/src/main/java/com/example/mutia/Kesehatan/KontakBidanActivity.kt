package com.example.mutia.Kesehatan

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mutia.Data.Api.RetrofitClient
import com.example.mutia.Data.model.Kontak
import com.example.mutia.R
import com.example.mutia.databinding.ActivityKontakBidanBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class KontakBidanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityKontakBidanBinding
    private val dataList = mutableListOf<Kontak>()
    private lateinit var adapter: KontakAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityKontakBidanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Kontak Bidan & Dokter"
            subtitle = "MomCare"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setLogo(R.drawable.momcare_logo_toolbar)   // logo seperti halaman lain
            setDisplayUseLogoEnabled(true)
        }

        adapter = KontakAdapter(
            list = dataList,
            waTersedia = cekWhatsappTerpasang(),
            onTelepon = { bukaTelepon(it) },
            onWhatsapp = { bukaWhatsapp(it) },
            onEdit = { tampilkanForm(it) },
            onHapus = { konfirmasiHapus(it) }
        )
        binding.rvKontak.layoutManager = LinearLayoutManager(this)
        binding.rvKontak.adapter = adapter

        binding.btnAddKontak.setOnClickListener {
            tampilkanForm()
        }

        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val result = RetrofitClient.kontakBidanService.getKontakBidan(RetrofitClient.API_KEY)
                withContext(Dispatchers.Main) {
                    dataList.clear()
                    dataList.addAll(result)
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@KontakBidanActivity, "Gagal memuat kontak: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Form dipakai untuk tambah (kontak == null) dan edit (kontak != null)
    private fun tampilkanForm(kontak: Kontak? = null) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
        }

        val inputNama = EditText(this).apply { hint = "Nama (contoh: dr. Sarah, Sp.OG)" }
        val inputPeran = EditText(this).apply { hint = "Peran (contoh: Dokter Spesialis Kandungan)" }
        val inputTelepon = EditText(this).apply {
            hint = "No Telepon (contoh: 081234567890)"
            inputType = InputType.TYPE_CLASS_PHONE
        }
        val inputTempat = EditText(this).apply { hint = "Tempat Praktik" }

        // Mode edit: isi form dengan data lama
        if (kontak != null) {
            inputNama.setText(kontak.nama)
            inputPeran.setText(kontak.peran)
            inputTelepon.setText(kontak.noTelepon)
            inputTempat.setText(kontak.tempatPraktik)
        }

        layout.addView(inputNama)
        layout.addView(inputPeran)
        layout.addView(inputTelepon)
        layout.addView(inputTempat)

        AlertDialog.Builder(this)
            .setTitle(if (kontak == null) "Tambah Kontak Bidan/Dokter" else "Edit Kontak Bidan/Dokter")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val nama = inputNama.text.toString().trim()
                val peran = inputPeran.text.toString().trim()
                val telepon = inputTelepon.text.toString().trim()
                val tempat = inputTempat.text.toString().trim()

                if (nama.isNotEmpty() && telepon.isNotEmpty()) {
                    if (kontak == null) {
                        kirimDataKeSupabase(nama, peran, telepon, tempat)
                    } else {
                        editDataDiSupabase(kontak.id, nama, peran, telepon, tempat)
                    }
                } else {
                    Toast.makeText(this, "Nama dan No Telepon harus diisi!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun kirimDataKeSupabase(nama: String, peran: String, telepon: String, tempat: String) {
        val body = mapOf(
            "nama" to nama,
            "peran" to peran,
            "no_telepon" to telepon,
            "tempat_praktik" to tempat
        )

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.kontakBidanService.addKontakBidan(RetrofitClient.API_KEY, body)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@KontakBidanActivity, "Berhasil menambah kontak", Toast.LENGTH_SHORT).show()
                        loadData()
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("SUPABASE", "POST kontak_bidan gagal: ${response.code()}\n$errorBody")
                        Toast.makeText(this@KontakBidanActivity, "Gagal menyimpan kontak (${response.code()})", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@KontakBidanActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun editDataDiSupabase(id: Long, nama: String, peran: String, telepon: String, tempat: String) {
        val body = mapOf(
            "nama" to nama,
            "peran" to peran,
            "no_telepon" to telepon,
            "tempat_praktik" to tempat
        )

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // Filter PostgREST: id=eq.<id>
                val response = RetrofitClient.kontakBidanService.editKontakBidan(RetrofitClient.API_KEY, "eq.$id", body)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@KontakBidanActivity, "Berhasil mengubah kontak", Toast.LENGTH_SHORT).show()
                        loadData()
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("SUPABASE", "PATCH kontak_bidan gagal: ${response.code()}\n$errorBody")
                        Toast.makeText(this@KontakBidanActivity, "Gagal mengubah kontak (${response.code()})", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@KontakBidanActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun konfirmasiHapus(kontak: Kontak) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Kontak")
            .setMessage("Yakin ingin menghapus kontak ${kontak.nama}?")
            .setPositiveButton("Hapus") { _, _ -> hapusDataDiSupabase(kontak.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusDataDiSupabase(id: Long) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.kontakBidanService.deleteKontakBidan(RetrofitClient.API_KEY, "eq.$id")
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@KontakBidanActivity, "Kontak dihapus", Toast.LENGTH_SHORT).show()
                        loadData()
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("SUPABASE", "DELETE kontak_bidan gagal: ${response.code()}\n$errorBody")
                        Toast.makeText(this@KontakBidanActivity, "Gagal menghapus kontak (${response.code()})", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@KontakBidanActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Membuka aplikasi Telepon dengan nomor sudah terisi, tinggal tekan tombol call
    // (ACTION_DIAL tidak butuh izin CALL_PHONE)
    private fun bukaTelepon(kontak: Kontak) {
        val nomor = kontak.noTelepon.filter { it.isDigit() || it == '+' }
        bukaDialer(nomor)
    }

    // Membuka aplikasi telepon dengan nomor terisi (belum langsung menelepon)
    private fun bukaDialer(nomor: String) {
        try {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$nomor")))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Aplikasi telepon tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    // Membuka chat WhatsApp ke nomor kontak (format internasional tanpa +, mis. 6281234567890)
    private fun bukaWhatsapp(kontak: Kontak) {
        val nomor = formatNomorWhatsapp(kontak.noTelepon)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$nomor"))
        val paket = paketWhatsappTerpasang()
        if (paket != null) intent.setPackage(paket)
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "WhatsApp tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    // 0812... -> 62812... ; +62 812-... -> 62812...
    private fun formatNomorWhatsapp(noTelepon: String): String {
        val angka = noTelepon.filter { it.isDigit() }
        return if (angka.startsWith("0")) "62" + angka.substring(1) else angka
    }

    private fun cekWhatsappTerpasang(): Boolean = paketWhatsappTerpasang() != null

    // WhatsApp biasa atau WhatsApp Business (paket harus didaftarkan di <queries> pada Manifest)
    private fun paketWhatsappTerpasang(): String? {
        val daftarPaket = listOf("com.whatsapp", "com.whatsapp.w4b")
        return daftarPaket.firstOrNull { paket ->
            try {
                packageManager.getPackageInfo(paket, 0)
                true
            } catch (e: PackageManager.NameNotFoundException) {
                false
            }
        }
    }

    // Option menu (titik tiga) di toolbar
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_kontak_bidan, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.menuMuatUlang -> {
                loadData()      // ambil ulang data dari Supabase
                Toast.makeText(this, "Memuat ulang kontak...", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.menuDarurat -> {
                // 119 = layanan darurat medis / ambulans (PSC 119)
                AlertDialog.Builder(this)
                    .setTitle("Telepon Darurat")
                    .setMessage("Buka aplikasi telepon untuk menghubungi 119 (layanan darurat medis/ambulans)?")
                    .setPositiveButton("Buka Telepon") { _, _ -> bukaDialer("119") }
                    .setNegativeButton("Batal", null)
                    .show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
