package com.example.mutia.Data.Dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.mutia.Data.Entity.JadwalEntity

@Dao
interface JadwalDao {
    @Query("SELECT * FROM jadwal ORDER BY dateKey ASC, jam ASC")
    suspend fun getAll(): List<JadwalEntity>

    // Mengembalikan id baris baru (dipakai sebagai id alarm/notifikasi pengingat)
    @Insert
    suspend fun insert(jadwal: JadwalEntity): Long

    @Query("DELETE FROM jadwal WHERE id = :id")
    suspend fun deleteById(id: Int)

    // Hapus beberapa jadwal sekaligus (dipakai menu "Hapus Jadwal yang Lewat")
    @Query("DELETE FROM jadwal WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Int>)
}