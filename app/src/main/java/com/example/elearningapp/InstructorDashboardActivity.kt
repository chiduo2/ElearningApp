package com.example.elearningapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.elearningapp.data.local.SessionManager
import com.example.elearningapp.data.remote.ApiClient
import com.example.elearningapp.ui.VideoAdapter
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.*

class InstructorDashboardActivity : AppCompatActivity() {

    private val api = ApiClient.create()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var session: SessionManager
    private lateinit var adapter: VideoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_instructor_dashboard)

        session = SessionManager(this)
        val token = session.getToken() ?: ""

        val rv = findViewById<RecyclerView>(R.id.rvVideos)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = VideoAdapter(emptyList()) { /* optionally preview */ }
        rv.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabUpload).setOnClickListener {
            startActivity(Intent(this, UploadVideoActivity::class.java))
        }

        loadVideos(token)
    }

    override fun onResume() {
        super.onResume()
        loadVideos(session.getToken() ?: "")
    }

    private fun loadVideos(token: String) {
        scope.launch {
            try {
                val res = withContext(Dispatchers.IO) { api.listVideos("Bearer $token") }
                if (res.success) adapter.submit(res.data)
            } catch (_: Exception) {}
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
