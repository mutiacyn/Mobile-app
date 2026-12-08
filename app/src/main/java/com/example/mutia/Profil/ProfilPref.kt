// LOKASI: package Profil -> ProfilPref.kt
// FUNGSI: simpan & baca data profil Ibu (nama, email, telepon, foto) di HP
package com.example.mutia.Profil

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File

data class DataProfil(
    val nama: String,
    val email: String,
    val telepon: String
)

object ProfilPref {

    // File TERPISAH dari "user_pref" (yang di-clear saat logout), supaya profil tidak hilang
    private const val PREF_NAME = "profil_pref"
    private const val KEY_NAMA = "nama"
    private const val KEY_EMAIL = "email"
    private const val KEY_TELEPON = "telepon"

    private const val NAMA_FILE_FOTO = "foto_profil.jpg"
    private const val UKURAN_MAKS_FOTO = 512   // px, cukup untuk avatar & hemat memori

    // Data awal (sama seperti teks profil sebelumnya)
    private const val DEFAULT_NAMA = "Ibu Mutia Ayu Pramesti"
    private const val DEFAULT_EMAIL = "mutia.pramesti@gmail.com"
    private const val DEFAULT_TELEPON = "+62 812-3456-7890"

    fun baca(context: Context): DataProfil {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return DataProfil(
            nama = pref.getString(KEY_NAMA, DEFAULT_NAMA) ?: DEFAULT_NAMA,
            email = pref.getString(KEY_EMAIL, DEFAULT_EMAIL) ?: DEFAULT_EMAIL,
            telepon = pref.getString(KEY_TELEPON, DEFAULT_TELEPON) ?: DEFAULT_TELEPON
        )
    }

    fun simpan(context: Context, data: DataProfil) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NAMA, data.nama)
            .putString(KEY_EMAIL, data.email)
            .putString(KEY_TELEPON, data.telepon)
            .apply()
    }

    // Nama panggilan untuk sapaan Beranda: "Ibu Mutia Ayu Pramesti" -> "Ibu Mutia"
    fun namaPanggilan(nama: String): String {
        val kata = nama.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val tanpaSapaan = kata.dropWhile { it.equals("Ibu", true) || it.equals("Bu", true) }
        val depan = tanpaSapaan.firstOrNull() ?: return "Ibu"
        return "Ibu $depan"
    }

    // ===== Foto profil (disimpan sebagai file di penyimpanan internal aplikasi) =====

    fun fileFoto(context: Context): File = File(context.filesDir, NAMA_FILE_FOTO)

    fun adaFoto(context: Context): Boolean = fileFoto(context).exists()

    // Salin foto pilihan galeri ke penyimpanan aplikasi (diperkecil maks 512 px).
    // Disalin agar foto tetap tampil walaupun foto aslinya dihapus dari galeri.
    fun simpanFoto(context: Context, uri: Uri): Boolean {
        return try {
            // 1) Baca ukuran asli saja untuk menentukan skala
            val opsiUkuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opsiUkuran)
            }
            var skala = 1
            while (opsiUkuran.outWidth / (skala * 2) >= UKURAN_MAKS_FOTO &&
                opsiUkuran.outHeight / (skala * 2) >= UKURAN_MAKS_FOTO
            ) skala *= 2

            // 2) Baca gambar dengan skala tersebut lalu simpan sebagai JPEG
            val opsi = BitmapFactory.Options().apply { inSampleSize = skala }
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opsi)
            } ?: return false

            fileFoto(context).outputStream().use {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)
            }
            bitmap.recycle()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun hapusFoto(context: Context) {
        fileFoto(context).delete()
    }
}
