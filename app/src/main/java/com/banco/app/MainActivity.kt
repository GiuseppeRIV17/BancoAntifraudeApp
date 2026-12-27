package com.banco.app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.content.Intent
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvResultado = findViewById<TextView>(R.id.tvResultado)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                tvResultado.text = "Por favor ingresa correo y contraseña"
                return@setOnClickListener
            }

            tvResultado.text = "Validando..."
            val request = LoginRequest(email, password)

            RetrofitClient.api.login(request).enqueue(object : Callback<LoginResponse> {
                override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val user = response.body()!!
                        tvResultado.setTextColor(getColor(android.R.color.holo_green_dark))
                        tvResultado.text = "Bienvenido: ${user.nombre}\nRol: ${user.rol}"
                        Toast.makeText(this@MainActivity, "Login exitoso (${user.rol})", Toast.LENGTH_SHORT).show()
                    } else {
                        tvResultado.setTextColor(getColor(android.R.color.holo_red_dark))
                        tvResultado.text = "Credenciales inválidas (${response.code()})"
                    }
                    val user = response.body()!!
                    tvResultado.setTextColor(getColor(android.R.color.holo_green_dark))
                    tvResultado.text = "Bienvenido: ${user.nombre}\nRol: ${user.rol}"

                    val intent = Intent(this@MainActivity, DashboardActivity::class.java)
                    intent.putExtra("NOMBRE", user.nombre)
                    intent.putExtra("ROL", user.rol)
                    intent.putExtra("CUENTA", user.numeroCuenta)
                    startActivity(intent)
                }

                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    tvResultado.setTextColor(getColor(android.R.color.holo_red_dark))
                    tvResultado.text = "Error de conexión: ${t.message}"
                }
            })
        }
    }
}