package com.banco.app

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DashboardActivity : AppCompatActivity() {

    private lateinit var tvCuentas: TextView
    private lateinit var tvTransacciones: TextView
    private lateinit var tvResultadoTx: TextView
    private var numeroCuentaOrigen: String = "4152313800001111"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val nombre = intent.getStringExtra("NOMBRE") ?: "Usuario"
        val rol = intent.getStringExtra("ROL") ?: "CLIENTE"
        numeroCuentaOrigen = intent.getStringExtra("CUENTA") ?: "4152313800001111"

        val tvBienvenida = findViewById<TextView>(R.id.tvBienvenida)
        val tvRolInfo = findViewById<TextView>(R.id.tvRolInfo)
        val panelTransferencia = findViewById<LinearLayout>(R.id.panelTransferencia)
        val etCuentaDestino = findViewById<EditText>(R.id.etCuentaDestino)
        val etMonto = findViewById<EditText>(R.id.etMonto)
        val cbSimularAtaque = findViewById<CheckBox>(R.id.cbSimularAtaque)
        val btnTransferir = findViewById<Button>(R.id.btnTransferir)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)

        tvCuentas = findViewById(R.id.tvCuentas)
        tvTransacciones = findViewById(R.id.tvTransacciones)
        tvResultadoTx = findViewById(R.id.tvResultadoTx)

        tvBienvenida.text = "Hola, $nombre"
        tvRolInfo.text = if (rol == "ADMIN") "Panel de Auditoría (ADMIN)" else "Cuenta origen: $numeroCuentaOrigen"

        // El ADMIN solo audita, no hace transferencias
        if (rol == "ADMIN") {
            panelTransferencia.visibility = View.GONE
        }

        btnTransferir.setOnClickListener {
            val destino = etCuentaDestino.text.toString().trim()
            val monto = etMonto.text.toString().trim().toDoubleOrNull()
            val simular = cbSimularAtaque.isChecked

            if (destino.isEmpty() || monto == null || monto <= 0) {
                tvResultadoTx.setTextColor(getColor(android.R.color.holo_red_dark))
                tvResultadoTx.text = "Ingresa una cuenta destino y monto válido."
                return@setOnClickListener
            }

            tvResultadoTx.setTextColor(getColor(android.R.color.darker_gray))
            tvResultadoTx.text = "Evaluando con Red Neuronal IA..."

            val req = TransferenciaRequest(numeroCuentaOrigen, destino, monto, simular)
            RetrofitClient.api.transferir(req).enqueue(object : Callback<TransaccionDTO> {
                override fun onResponse(call: Call<TransaccionDTO>, response: Response<TransaccionDTO>) {
                    if (response.isSuccessful && response.body() != null) {
                        val tx = response.body()!!
                        val color = when (tx.dictamenIa) {
                            "APPROVE" -> android.R.color.holo_green_dark
                            "REVIEW" -> android.R.color.holo_orange_dark
                            else -> android.R.color.holo_red_dark
                        }
                        tvResultadoTx.setTextColor(getColor(color))
                        tvResultadoTx.text = "Dictamen IA: ${tx.dictamenIa} (${String.format("%.2f", tx.probabilidadFraude * 100)}%)\nEstatus: ${tx.estatusOperacion}"
                        cargarDatos()
                    } else {
                        tvResultadoTx.setTextColor(getColor(android.R.color.holo_red_dark))
                        tvResultadoTx.text = "Error en operación (${response.code()})"
                    }
                }

                override fun onFailure(call: Call<TransaccionDTO>, t: Throwable) {
                    tvResultadoTx.setTextColor(getColor(android.R.color.holo_red_dark))
                    tvResultadoTx.text = "Error de conexión: ${t.message}"
                }
            })
        }

        btnCerrarSesion.setOnClickListener {
            finish()
        }

        cargarDatos()
    }

    private fun cargarDatos() {
        RetrofitClient.api.listarCuentas().enqueue(object : Callback<List<CuentaDTO>> {
            override fun onResponse(call: Call<List<CuentaDTO>>, response: Response<List<CuentaDTO>>) {
                if (response.isSuccessful && response.body() != null) {
                    val texto = response.body()!!.joinToString("\n\n") { c ->
                        "• ${c.numeroCuenta} (${c.tipoCuenta})\n  Saldo: $${String.format("%,.2f", c.saldo)} MXN"
                    }
                    tvCuentas.text = if (texto.isNotEmpty()) texto else "Sin cuentas registradas."
                } else {
                    tvCuentas.text = "Error cargando cuentas (${response.code()})"
                }
            }

            override fun onFailure(call: Call<List<CuentaDTO>>, t: Throwable) {
                tvCuentas.text = "Error: ${t.message}"
            }
        })

        RetrofitClient.api.listarTransacciones().enqueue(object : Callback<List<TransaccionDTO>> {
            override fun onResponse(call: Call<List<TransaccionDTO>>, response: Response<List<TransaccionDTO>>) {
                if (response.isSuccessful && response.body() != null) {
                    val texto = response.body()!!.joinToString("\n\n") { tx ->
                        "#${tx.idTransaccion} | $${String.format("%.2f", tx.monto)} → ${tx.cuentaDestino}\nIA: ${tx.dictamenIa} (${String.format("%.2f", tx.probabilidadFraude * 100)}%) | ${tx.estatusOperacion}"
                    }
                    tvTransacciones.text = if (texto.isNotEmpty()) texto else "Sin transacciones aún."
                } else {
                    tvTransacciones.text = "Error cargando historial (${response.code()})"
                }
            }

            override fun onFailure(call: Call<List<TransaccionDTO>>, t: Throwable) {
                tvTransacciones.text = "Error: ${t.message}"
            }
        })
    }
}