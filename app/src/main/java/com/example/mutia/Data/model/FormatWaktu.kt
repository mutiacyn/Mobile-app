package com.example.mutia.Data.model

import java.text.SimpleDateFormat
import java.util.Locale

fun FormatWaktu(tanggal: String, jam: String): String {
    val teks = try {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(tanggal)
        SimpleDateFormat("d MMMM yyyy", Locale("id", "ID")).format(parsed!!)
    } catch (e: Exception) {
        tanggal
    }
    return "$teks • ${jam.replace(':', '.')} WIB"
}