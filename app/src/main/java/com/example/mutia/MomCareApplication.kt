// LOKASI: package utama -> MomCareApplication.kt
// FUNGSI: dijalankan pertama kali saat aplikasi dibuka; mengunci aplikasi ke mode TERANG
package com.example.mutia

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class MomCareApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Semua layout didesain dengan warna terang. Tanpa ini, saat HP memakai mode gelap
        // latar menjadi hitam, teks tidak terbaca, dan ikon status bar ikut pudar.
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
    }
}
