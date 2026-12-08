package com.example.mutia.Kesehatan

import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mutia.Data.Api.RetrofitClient
import com.example.mutia.Data.model.CatatanKesehatan
import com.example.mutia.Data.model.JenisKesehatan
import com.example.mutia.R
import com.example.mutia.databinding.ActivityCatatanKesehatanBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CatatanKesehatanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatatanKesehatanBinding
    private val dataList = mutableListOf<CatatanKesehatan>()
    private lateinit var adapter: CatatanKesehatanAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityCatatanKesehatanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        setSupportActionBar(binding.toolbar)

        supportActionBar?.apply {
            title = "Riwayat & Catatan Kesehatan"
            subtitle = "MomCare"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setLogo(R.drawable.momcare_logo_toolbar)   // logo seperti halaman lain
            setDisplayUseLogoEnabled(true)
        }

        adapter = CatatanKesehatanAdapter(
            list = dataList,
            onEdit = { tampilkanForm(it) },
            onHapus = { konfirmasiHapus(it) }
        )
        binding.rvCatatan.layoutManager = LinearLayoutManager(this)
        binding.rvCatatan.adapter = adapter

        binding.btnAddCatatan.setOnClickListener {
            tampilkanForm()
        }

        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    RetrofitClient.kesehatanService.getKesehatan(
                        RetrofitClient.API_KEY
                    )
                }

                dataList.clear()
                dataList.addAll(result)
                adapter.notifyDataSetChanged()

                Log.d("SUPABASE", "GET berhasil. Jumlah data: ${result.size}")

            } catch (e: Exception) {
                Log.e("SUPABASE", "Gagal mengambil data", e)

                Toast.makeText(
                    this@CatatanKesehatanActivity,
                    "Gagal memuat data: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Form dipakai untuk tambah (catatan == null) dan edit (catatan != null)
    private fun tampilkanForm(catatan: CatatanKesehatan? = null) {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
        }

        val labelJenis = TextView(this).apply { text = "Jenis" }

        // Jenis dipilih dari daftar baku agar bisa dibaca kartu Parameter Vital
        val spinnerJenis = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@CatatanKesehatanActivity,
                android.R.layout.simple_spinner_dropdown_item,
                JenisKesehatan.semua
            )
        }

        val inputNilai = EditText(this)

        val inputKeterangan = EditText(this).apply {
            hint = "Keterangan"
        }

        // Petunjuk & tipe keyboard nilai menyesuaikan jenis yang dipilih
        spinnerJenis.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val jenis = JenisKesehatan.semua[position]
                inputNilai.hint = JenisKesehatan.contohNilai(jenis)
                inputNilai.inputType = when (jenis) {
                    JenisKesehatan.BERAT, JenisKesehatan.SUHU ->
                        InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                    JenisKesehatan.NADI -> InputType.TYPE_CLASS_NUMBER
                    else -> InputType.TYPE_CLASS_TEXT
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Mode edit: isi form dengan data lama
        if (catatan != null) {
            val index = JenisKesehatan.semua.indexOf(catatan.jenis)
            if (index >= 0) spinnerJenis.setSelection(index)
            inputNilai.setText(catatan.nilai)
            inputKeterangan.setText(catatan.keterangan)
        }

        layout.addView(labelJenis)
        layout.addView(spinnerJenis)
        layout.addView(inputNilai)
        layout.addView(inputKeterangan)

        AlertDialog.Builder(this)
            .setTitle(if (catatan == null) "Tambah Catatan Kesehatan" else "Edit Catatan Kesehatan")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->

                val jenis = spinnerJenis.selectedItem.toString()
                val nilai = JenisKesehatan.normalisasiNilai(jenis, inputNilai.text.toString())
                val keterangan = inputKeterangan.text.toString().trim()

                if (nilai == null) {
                    Toast.makeText(
                        this@CatatanKesehatanActivity,
                        "Nilai tidak valid. ${JenisKesehatan.contohNilai(jenis)}",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setPositiveButton
                }

                if (catatan == null) {
                    val tanggal = SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.US
                    ).format(Date())

                    val jam = SimpleDateFormat(
                        "HH:mm",
                        Locale.US
                    ).format(Date())

                    kirimDataKeSupabase(
                        jenis,
                        nilai,
                        tanggal,
                        jam,
                        keterangan
                    )
                } else {
                    editDataDiSupabase(catatan.id, jenis, nilai, keterangan)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun kirimDataKeSupabase(
        jenis: String,
        nilai: String,
        tanggal: String,
        jam: String,
        keterangan: String
    ) {

        val body = mapOf(
            "jenis" to jenis,
            "nilai" to nilai,
            "tanggal" to tanggal,
            "jam" to jam,
            "keterangan" to keterangan
        )

        Log.d("SUPABASE", "Data yang akan dikirim: $body")

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.kesehatanService.addKesehatan(
                        RetrofitClient.API_KEY,
                        body
                    )
                }

                Log.d("SUPABASE", "Kode respons: ${response.code()}")

                if (response.isSuccessful) {
                    Log.d("SUPABASE", "Berhasil menyimpan data")
                    Toast.makeText(this@CatatanKesehatanActivity, "Catatan tersimpan", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("SUPABASE", "HTTP ERROR: ${response.code()}\n$errorBody")
                    Toast.makeText(this@CatatanKesehatanActivity, "Gagal menyimpan (${response.code()})", Toast.LENGTH_LONG).show()
                }

            } catch (e: Exception) {
                Log.e("SUPABASE", "EXCEPTION: ${e.message}", e)
                Toast.makeText(this@CatatanKesehatanActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun editDataDiSupabase(id: Long, jenis: String, nilai: String, keterangan: String) {
        val body = mapOf(
            "jenis" to jenis,
            "nilai" to nilai,
            "keterangan" to keterangan
        )

        lifecycleScope.launch {
            try {
                // Filter PostgREST: id=eq.<id>
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.kesehatanService.editKesehatan(RetrofitClient.API_KEY, "eq.$id", body)
                }

                if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                    Toast.makeText(this@CatatanKesehatanActivity, "Catatan diperbarui", Toast.LENGTH_SHORT).show()
                    loadData()
                } else if (response.isSuccessful) {
                    // Berhasil tapi tidak ada baris berubah (biasanya policy UPDATE di Supabase belum ada)
                    Toast.makeText(this@CatatanKesehatanActivity, "Tidak ada data yang berubah", Toast.LENGTH_LONG).show()
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("SUPABASE", "PATCH catatan_kesehatan gagal: ${response.code()}\n$errorBody")
                    Toast.makeText(this@CatatanKesehatanActivity, "Gagal memperbarui (${response.code()})", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e("SUPABASE", "EXCEPTION: ${e.message}", e)
                Toast.makeText(this@CatatanKesehatanActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun konfirmasiHapus(catatan: CatatanKesehatan) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Catatan")
            .setMessage(
                "Yakin ingin menghapus catatan ${catatan.jenis} " +
                        "${JenisKesehatan.nilaiLengkap(catatan.jenis, catatan.nilai)}?"
            )
            .setPositiveButton("Hapus") { _, _ -> hapusDataDiSupabase(catatan.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusDataDiSupabase(id: Long) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.kesehatanService.deleteKesehatan(RetrofitClient.API_KEY, "eq.$id")
                }

                if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                    Toast.makeText(this@CatatanKesehatanActivity, "Catatan dihapus", Toast.LENGTH_SHORT).show()
                    loadData()
                } else if (response.isSuccessful) {
                    // Berhasil tapi tidak ada baris terhapus (biasanya policy DELETE di Supabase belum ada)
                    Toast.makeText(this@CatatanKesehatanActivity, "Tidak ada data yang terhapus", Toast.LENGTH_LONG).show()
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("SUPABASE", "DELETE catatan_kesehatan gagal: ${response.code()}\n$errorBody")
                    Toast.makeText(this@CatatanKesehatanActivity, "Gagal menghapus (${response.code()})", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e("SUPABASE", "EXCEPTION: ${e.message}", e)
                Toast.makeText(this@CatatanKesehatanActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Option menu (titik tiga) di toolbar
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_catatan_kesehatan, menu)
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
                Toast.makeText(this, "Memuat ulang data...", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
