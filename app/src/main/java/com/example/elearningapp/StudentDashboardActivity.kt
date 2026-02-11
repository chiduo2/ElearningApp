package com.example.elearningapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.elearningapp.data.local.SessionManager
import com.example.elearningapp.data.remote.ApiClient
import com.example.elearningapp.ui.VideoAdapter
import kotlinx.coroutines.*

class StudentDashboardActivity : AppCompatActivity() {

    private val api = ApiClient.create()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_dashboard)

        session = SessionManager(this)
        val token = session.getToken() ?: ""

        val rv = findViewById<RecyclerView>(R.id.rvVideos)
        rv.layoutManager = LinearLayoutManager(this)

        val adapter = VideoAdapter(emptyList()) { video ->
            startActivity(Intent(this, PlayerActivity::class.java).apply {
                putExtra("VIDEO_URL", video.video_url)
            })
        }

        rv.adapter = adapter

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
