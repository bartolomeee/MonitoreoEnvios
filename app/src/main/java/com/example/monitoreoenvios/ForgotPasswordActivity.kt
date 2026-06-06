package com.example.monitoreoenvios

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ForgotPasswordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val btnSend = findViewById<Button>(R.id.btnSend)

        btnSend.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Ingrese su email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            doForgot(email)
        }
    }

    private fun doForgot(email: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://demoapp2026.alwaysdata.net/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(ApiService::class.java)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = api.forgot(ForgotRequest(email))
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ForgotPasswordActivity, response.message, Toast.LENGTH_LONG).show()
                    if (response.success) finish()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ForgotPasswordActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}