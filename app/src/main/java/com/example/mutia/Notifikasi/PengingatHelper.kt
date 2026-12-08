// LOKASI: package Notifikasi -> PengingatHelper.kt
// FUNGSI: membuat channel notifikasi, memasang & membatalkan alarm pengingat jadwal
package com.example.mutia.Notifikasi

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object PengingatHelper {

    const val CHANNEL_ID = "pengingat_jadwal"
    private const val CHANNEL_NAMA = "Pengingat Jadwal"

    // Nama data yang dikirim ke PengingatReceiver
    const val EXTRA_ID = "extra_id"
    const val EXTRA_JUDUL = "extra_judul"
    const val EXTRA_JAM = "extra_jam"

    private const val SATU_JAM_MS = 60 * 60 * 1000L

    // Membuat channel notifikasi (aman dipanggil berkali-kali; jika sudah ada tidak dibuat ulang)
    fun buatChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAMA,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Pengingat 1 jam sebelum jadwal pemeriksaan/rutinitas Ibu"
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    // Memasang alarm 1 jam sebelum jadwal.
    // - Jika jadwal kurang dari 1 jam lagi -> alarm tepat di waktu jadwal
    // - Jika jadwal sudah lewat -> tidak dipasang (return false)
    fun jadwalkan(context: Context, id: Int, judul: String, dateKey: String, jam: String): Boolean {
        val waktuJadwal = try {
            LocalDateTime.of(LocalDate.parse(dateKey), LocalTime.parse(jam))
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        } catch (e: Exception) {
            return false   // format tanggal/jam tidak valid
        }

        val sekarang = System.currentTimeMillis()
        if (waktuJadwal <= sekarang) return false

        val waktuNotif = (waktuJadwal - SATU_JAM_MS).let { if (it <= sekarang) waktuJadwal else it }

        val intent = Intent(context, PengingatReceiver::class.java).apply {
            putExtra(EXTRA_ID, id)
            putExtra(EXTRA_JUDUL, judul)
            putExtra(EXTRA_JAM, jam)
        }

        // setAndAllowWhileIdle tidak butuh izin SCHEDULE_EXACT_ALARM (waktunya bisa sedikit mundur)
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            waktuNotif,
            buatPendingIntent(context, id, intent)
        )
        return true
    }

    // Membatalkan alarm (dan notifikasi yang mungkin sudah tampil) untuk jadwal ini
    fun batalkan(context: Context, id: Int) {
        val intent = Intent(context, PengingatReceiver::class.java)
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.cancel(buatPendingIntent(context, id, intent))
        NotificationManagerCompat.from(context).cancel(id)
    }

    // requestCode = id jadwal, supaya tiap jadwal punya alarm sendiri yang bisa dibatalkan
    private fun buatPendingIntent(context: Context, id: Int, intent: Intent): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
}
