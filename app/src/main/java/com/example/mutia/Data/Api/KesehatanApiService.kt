
package com.example.mutia.Data.Api

import com.example.mutia.Data.model.CatatanKesehatan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface KesehatanApiService {

    // GET: mengambil semua catatan kesehatan
    @Headers("Accept-Profile: mobile")
    @GET("catatan_kesehatan")
    suspend fun getKesehatan(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "tanggal.desc,jam.desc,id.desc"
    ): List<CatatanKesehatan>

    // POST: menambahkan catatan kesehatan
    @Headers(
        "Content-Profile: mobile",
        "Prefer: return=representation"
    )
    @POST("catatan_kesehatan")
    suspend fun addKesehatan(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<List<CatatanKesehatan>>

    // PATCH: mengedit catatan berdasarkan ID
    @Headers(
        "Content-Profile: mobile",
        "Prefer: return=representation"
    )
    @PATCH("catatan_kesehatan")
    suspend fun editKesehatan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<List<CatatanKesehatan>>

    // DELETE: menghapus catatan berdasarkan ID
    @Headers(
        "Content-Profile: mobile",
        "Prefer: return=representation"
    )
    @DELETE("catatan_kesehatan")
    suspend fun deleteKesehatan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<List<CatatanKesehatan>>
}
