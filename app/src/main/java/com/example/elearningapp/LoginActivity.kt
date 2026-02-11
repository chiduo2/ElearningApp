package com.example.elearningapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.elearningapp.data.local.SessionManager
import com.example.elearningapp.data.remote.ApiClient
import com.example.elearningapp.model.LoginRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private val api = ApiClient.create()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        session = SessionManager(this)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val tvMessage = findViewById<TextView>(R.id.tvMessage)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnGoRegister = findViewById<Button>(R.id.btnGoRegister)

        btnGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnLogin.setOnClickListener {
            tvMessage.text = ""
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString()

            scope.launch {
                btnLogin.isEnabled = false
                try {
                    val res = withContext(Dispatchers.IO) {
                        api.login(LoginRequest(email, pass))
                    }

                    if (res.success && res.data != null) {
                        val token = res.data.token
                        val role = res.data.user.role

                        session.saveToken(token)

                        val next = if (role == "instructor") {
                            Intent(this@LoginActivity, InstructorDashboardActivity::class.java)
                        } else {
                            Intent(this@LoginActivity, StudentDashboardActivity::class.java)
                        }

                        startActivity(next)
                        finish()
                    } else {
                        tvMessage.text = res.message
                    }
                } catch (e: Exception) {
                    tvMessage.text = e.message ?: "Network error"
                } finally {
                    btnLogin.isEnabled = true
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
