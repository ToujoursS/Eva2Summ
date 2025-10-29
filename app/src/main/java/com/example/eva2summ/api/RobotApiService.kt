package com.example.eva2summ.api

import retrofit2.http.Body
import retrofit2.http.POST

data class NavigationRequest(val destination: String)

interface RobotApiService {
    @POST("/navigate")
    suspend fun sendNavigationCommand(@Body request: NavigationRequest)
}
