// LOKASI: package Notifikasi -> PengingatReceiver.kt
// FUNGSI: menerima alarm dari PengingatHelper lalu menampilkan notifikasi pengingat jadwal
package com.example.mutia.Notifikasi

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.mutia.R
import com.example.mutia.SplashScreenActivity

class PengingatReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Android 13+: tanpa izin POST_NOTIFICATIONS notifikasi tidak boleh ditampilkan
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val id = intent.getIntExtra(PengingatHelper.EXTRA_ID, 0)
        val judul = intent.getStringExtra(PengingatHelper.EXTRA_JUDUL) ?: "Jadwal"
        val jam = (intent.getStringExtra(PengingatHelper.EXTRA_JAM) ?: "").replace(':', '.')

        PengingatHelper.buatChannel(context)

        // Saat diketuk buka SplashScreenActivity, supaya pengecekan login tetap berjalan
        val bukaAplikasi = Intent(context, SplashScreenActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingBuka = PendingIntent.getActivity(
            context,
            id,
            bukaAplikasi,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val teks = "Jadwal Ibu pukul $jam WIB. Jangan sampai terlewat ya, Bu!"
        val notifikasi = NotificationCompat.Builder(context, PengingatHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle("Pengingat: $judul")
            .setContentText(teks)
            .setStyle(NotificationCompat.BigTextStyle().bigText(teks))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingBuka)
            .setAutoCancel(true)   // notifikasi hilang setelah diketuk
            .build()

        try {
            NotificationManagerCompat.from(context).notify(id, notifikasi)
        } catch (e: SecurityException) {
            // izin dicabut tepat sebelum notifikasi tampil
        }
    }
}
