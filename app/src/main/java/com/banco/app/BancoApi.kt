package com.banco.app

import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Modelos de Auth
data class LoginRequest(val email: String, val password: String)
data class LoginResponse(
    val idUsuario: Int,
    val nombre: String,
    val rol: String,
    val numeroCuenta: String? = null
)
data class HealthResponse(val status: String, val servicio: String)

// Modelos de Cuentas y Transferencias (coinciden con tus entidades Java)
data class CuentaDTO(
    val idCuenta: Int,
    val idCliente: Int,
    val numeroCuenta: String,
    val tipoCuenta: String,
    val saldo: Double,
    val estatus: String
)

data class TransferenciaRequest(
    val cuentaOrigen: String,
    val cuentaDestino: String,
    val monto: Double,
    val simularAtaque: Boolean
)

data class TransaccionDTO(
    val idTransaccion: Int,
    val cuentaOrigen: Int,
    val cuentaDestino: String,
    val monto: Double,
    val probabilidadFraude: Double,
    val dictamenIa: String,
    val estatusOperacion: String
)

// Rutas de tu API en Spring Boot
interface BancoApiService {
    @GET("api/health")
    fun checkHealth(): Call<HealthResponse>

    @POST("api/auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @GET("api/cuentas")
    fun listarCuentas(): Call<List<CuentaDTO>>

    @GET("api/transacciones")
    fun listarTransacciones(): Call<List<TransaccionDTO>>

    @POST("api/transferencias")
    fun transferir(@Body request: TransferenciaRequest): Call<TransaccionDTO>
}

// Cliente singleton usando 127.0.0.1 con adb reverse
object RetrofitClient {
    private const val BASE_URL = "http://127.0.0.1:8080/"

    val api: BancoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BancoApiService::class.java)
    }
}