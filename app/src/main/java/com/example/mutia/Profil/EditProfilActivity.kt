// LOKASI: package Profil -> EditProfilActivity.kt
// FUNGSI: halaman Edit Profil: ganti foto (galeri), nama, email, dan nomor telepon
package com.example.mutia.Profil

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.signature.ObjectKey
import com.example.mutia.Jadwal.shapeBg
import com.example.mutia.R
import com.example.mutia.databinding.ActivityEditProfilBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditProfilActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfilBinding

    private var fotoBaru: Uri? = null      // foto yang baru dipilih (belum disimpan)
    private var fotoDihapus = false        // true jika Ibu menekan "Hapus Foto"

    // Photo Picker bawaan Android: tidak butuh izin akses galeri
    private val pilihFoto =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                fotoBaru = uri
                fotoDihapus = false
                tampilkanFoto()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditProfilBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Edit Profil"
            subtitle = "MomCare"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setLogo(R.drawable.momcare_logo_toolbar)
            setDisplayUseLogoEnabled(true)
        }

        // Isi form dengan data profil saat ini
        val data = ProfilPref.baca(this)
        binding.etNama.setText(data.nama)
        binding.etEmail.setText(data.email)
        binding.etTelepon.setText(data.telepon)

        binding.imgIkonKamera.background = shapeBg(this, Color.parseColor("#8A4B5E"), oval = true)
        tampilkanFoto()

        val bukaGaleri = View.OnClickListener {
            pilihFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        binding.btnGantiFoto.setOnClickListener(bukaGaleri)
        binding.frameFoto.setOnClickListener(bukaGaleri)

        binding.btnHapusFoto.setOnClickListener {
            fotoBaru = null
            fotoDihapus = true
            tampilkanFoto()
        }

        binding.btnSimpanProfil.setOnClickListener { simpan() }
    }

    // Pratinjau foto: foto baru > foto tersimpan > gambar bawaan
    private fun tampilkanFoto() {
        val fileFoto = ProfilPref.fileFoto(this)
        val request = when {
            fotoBaru != null -> Glide.with(this).load(fotoBaru)
            !fotoDihapus && fileFoto.exists() ->
                Glide.with(this).load(fileFoto).signature(ObjectKey(fileFoto.lastModified()))
            else -> Glide.with(this).load(R.drawable.logo_ibu_hamil)
        }
        request.circleCrop().into(binding.imgFoto)

        val adaFoto = fotoBaru != null || (!fotoDihapus && fileFoto.exists())
        binding.btnHapusFoto.visibility = if (adaFoto) View.VISIBLE else View.GONE
    }

    private fun simpan() {
        val nama = binding.etNama.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val telepon = binding.etTelepon.text.toString().trim()

        // Validasi sederhana
        binding.tilNama.error = null
        binding.tilEmail.error = null
        binding.tilTelepon.error = null
        var valid = true
        if (nama.length < 3) {
            binding.tilNama.error = "Nama minimal 3 huruf"
            valid = false
        }
        if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Format email tidak valid"
            valid = false
        }
        val angkaTelepon = telepon.filter { it.isDigit() }
        if (telepon.isNotEmpty() && (angkaTelepon.length !in 9..15 ||
                    !telepon.all { it.isDigit() || it in "+- " })
        ) {
            binding.tilTelepon.error = "Nomor telepon tidak valid"
            valid = false
        }
        if (!valid) return

        binding.btnSimpanProfil.isEnabled = false
        lifecycleScope.launch {
            ProfilPref.simpan(this@EditProfilActivity, DataProfil(nama, email, telepon))

            // Proses foto di background (membaca & mengecilkan gambar)
            val fotoBerhasil = withContext(Dispatchers.IO) {
                when {
                    fotoBaru != null -> ProfilPref.simpanFoto(this@EditProfilActivity, fotoBaru!!)
                    fotoDihapus -> { ProfilPref.hapusFoto(this@EditProfilActivity); true }
                    else -> true
                }
            }

            val pesan = if (fotoBerhasil) "Profil tersimpan" else "Profil tersimpan, tetapi foto gagal disimpan"
            Toast.makeText(this@EditProfilActivity, pesan, Toast.LENGTH_SHORT).show()
            finish()
        }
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
