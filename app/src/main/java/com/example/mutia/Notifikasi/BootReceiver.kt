// LOKASI: package Notifikasi -> BootReceiver.kt
// FUNGSI: setelah HP restart, pasang ulang semua pengingat dari Room (alarm Android hilang saat restart)
package com.example.mutia.Notifikasi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.mutia.Data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        // goAsync: receiver tetap hidup sampai pembacaan database selesai
        val pending = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                PengingatHelper.buatChannel(appContext)
                val semuaJadwal = AppDatabase.getInstance(appContext).jadwalDao().getAll()
                // Jadwal yang sudah lewat otomatis dilewati oleh jadwalkan()
                semuaJadwal.forEach { jadwal ->
                    PengingatHelper.jadwalkan(appContext, jadwal.id, jadwal.title, jadwal.dateKey, jadwal.jam)
                }
            } catch (e: Exception) {
                // gagal membaca database: lewati saja, aplikasi tetap aman
            } finally {
                pending.finish()
            }
        }
    }
}
