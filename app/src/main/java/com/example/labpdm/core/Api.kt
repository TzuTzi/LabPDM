package com.example.labpdm.core

import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object Api {
    // The PC running the server. From an emulator you can use "http://10.0.2.2:3003/api/".
    // A new address must also be added to res/xml/network_security_config.xml.
    private const val URL = "http://192.168.1.131:3003/api/"

    // set by AppContainer
    var tokenStore: TokenStore? = null

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val token = tokenStore?.token
            val request = if (token == null) chain.request() else
                chain.request().newBuilder().header("Authorization", "Bearer $token").build()
            val response = chain.proceed(request)
            // expired or rejected token: go back to the login screen
            if (response.code == 401 && token != null && tokenStore?.token == token) {
                tokenStore?.token = null
            }
            response
        }
        .build()

    private val gson = GsonBuilder().create()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
}
