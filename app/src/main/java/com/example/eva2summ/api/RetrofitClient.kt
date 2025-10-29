package com.example.eva2summ.api

import retrofit2.Retrofit //o Kit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    fun getInstance(): RobotApiService {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://${RobotIpManager.ipAddress}/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(RobotApiService::class.java)
    }
}
