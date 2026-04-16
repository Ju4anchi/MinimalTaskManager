package com.myapplication.data.remote

import com.squareup.moshi.Moshi
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory


object RetrofitClient {

    private const val BASE_URL =
        "https://crudcrud.com/api/87f04a2e9f9349f38b32142abeb009fd/"


    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).add(LocalDateJsonAdapter()).build()

    val api: TaskApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TaskApiService::class.java)
    }
}

