package com.example.monitoreoenvios

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

// --- Modelos de datos ---

data class LoginRequest(val email: String, val password: String)
data class ForgotRequest(val email: String)

data class TokenData(val token_value: String, val token_expired: String)
data class LoginResponse(val success: Boolean, val message: String, val data: TokenData?)
data class ForgotResponse(val success: Boolean, val message: String)

data class Vehicle(
    val id: Int,
    val plate: String,
    val speed: String,
    val latitude: Double,
    val longitude: Double,
    val angle: Float,
    val status: String
)
data class VehiclesResponse(val success: Boolean, val message: String, val data: List<Vehicle>)

data class NotificationItem(
    val id: Int,
    val invoice_number: String,
    val status: String,
    val created_at: String
)
data class NotificationsResponse(val success: Boolean, val message: String, val data: List<NotificationItem>)

// --- Interfaz Retrofit ---

interface ApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/v1/auth/forgot")
    suspend fun forgot(@Body request: ForgotRequest): ForgotResponse

    @GET("api/v1/vehicles")
    suspend fun getVehicles(@Header("Authorization") token: String): VehiclesResponse

    @GET("api/v1/notifications")
    suspend fun getNotifications(@Header("Authorization") token: String): NotificationsResponse
}