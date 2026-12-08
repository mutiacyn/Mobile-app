
package com.example.mutia.Data.Api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    const val BASE_URL = "https://tqkbljsdsabrtdqqetwi.supabase.co/rest/v1/"

    const val API_KEY = "sb_publishable_yOUFfoTwTtIkj4R-4iTAKg_RyumgidN"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val kesehatanService: KesehatanApiService by lazy {
        retrofit.create(KesehatanApiService::class.java)
    }

    val kontakBidanService: KontakApiService by lazy {
        retrofit.create(KontakApiService::class.java)
    }
}
