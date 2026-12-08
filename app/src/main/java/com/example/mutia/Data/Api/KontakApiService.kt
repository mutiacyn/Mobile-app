package com.example.mutia.Data.Api

import com.example.mutia.Data.model.Kontak
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface KontakApiService {
    @Headers("Accept-Profile: mobile")
    @GET("kontak_bidan")
    suspend fun getKontakBidan(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "nama.asc"
    ): List<Kontak>

    @Headers("Content-Profile: mobile")
    @POST("kontak_bidan")
    suspend fun addKontakBidan(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("kontak_bidan")
    suspend fun editKontakBidan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("kontak_bidan")
    suspend fun deleteKontakBidan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}