package com.example.elearningapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.elearningapp.data.remote.ApiClient
import com.example.elearningapp.model.RegisterRequest
import kotlinx.coroutines.*

class RegisterActivity : AppCompatActivity() {

    private val api = ApiClient.create()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        val rbStudent = findViewById<RadioButton>(R.id.rbStudent)
        val tvMessage = findViewById<TextView>(R.id.tvMessage)

        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnGoLogin = findViewById<Button>(R.id.btnGoLogin)

        btnGoLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        btnRegister.setOnClickListener {
            tvMessage.text = ""

            val username = etUsername.text.toString().trim()
            val fullName = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val role = if (rbStudent.isChecked) "student" else "instructor"

            if (username.isBlank() || fullName.isBlank() || email.isBlank() || password.length < 6) {
                tvMessage.text = "Fill all fields (password >= 6)"
                return@setOnClickListener
            }

            scope.launch {
                btnRegister.isEnabled = false
                btnRegister.text = "Registering..."

                try {
                    val res = withContext(Dispatchers.IO) {
                        api.register(
                            RegisterRequest(
                                username = username,
                                fullName = fullName,
                                email = email,
                                password = password,
                                role = role
                            )
                        )
                    }

                    tvMessage.text = res.message

                    if (res.success) {
                        // Go back to login
                        startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                        finish()
                    }
                } catch (e: Exception) {
                    tvMessage.text = e.message ?: "Network error"
                } finally {
                    btnRegister.isEnabled = true
                    btnRegister.text = "Register"
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
