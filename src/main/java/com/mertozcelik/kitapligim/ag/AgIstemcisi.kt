package com.mertozcelik.kitapligim.ag

import kotlinx.serialization.json.Json
import okhttp3.MediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object AgIstemcisi {

    private const val TEMEL_ADRES = "https://openlibrary.org/"

    private val json = Json {
        ignoreUnknownKeys = true
    }

    val servis: OpenLibraryServisi by lazy {
        Retrofit.Builder()
            .baseUrl(TEMEL_ADRES)
            .addConverterFactory(json.asConverterFactory(MediaType.get("application/json")))
            .build()
            .create(OpenLibraryServisi::class.java)
    }
}