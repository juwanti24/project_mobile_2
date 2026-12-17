package com.example.project_juwan.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val BASE_URL = "https://rfjxpqcljdjuoydgidgu.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_kzYBt4_Wz1c2BaJdujd2oQ_QJzabP_N"

    val service: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}