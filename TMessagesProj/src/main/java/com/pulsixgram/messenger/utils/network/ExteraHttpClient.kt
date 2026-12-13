package com.pulsixgram.messenger.utils.network

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object ExteraHttpClient {
    @JvmStatic
    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
}
