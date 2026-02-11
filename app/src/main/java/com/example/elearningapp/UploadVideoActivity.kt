package com.example.elearningapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.elearningapp.data.local.SessionManager
import com.example.elearningapp.data.remote.ApiClient
import com.example.elearningapp.data.remote.UriRequestBody
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class UploadVideoActivity : AppCompatActivity() {

    private val api = ApiClient.create()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var session: SessionManager

    private var pickedUri: Uri? = null

    private val pickVideo = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            // Persist permission so we can read it
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            pickedUri = uri
            findViewById<TextView>(R.id.tvFile).text = getDisplayName(uri) ?: uri.toString()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_video)

        session = SessionManager(this)

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etDesc = findViewById<EditText>(R.id.etDesc)
        val tvMsg = findViewById<TextView>(R.id.tvMsg)
        val btnPick = findViewById<Button>(R.id.btnPick)
        val btnUpload = findViewById<Button>(R.id.btnUpload)

        btnPick.setOnClickListener {
            tvMsg.text = ""
            pickVideo.launch(arrayOf("video/*"))
        }

        btnUpload.setOnClickListener {
            tvMsg.text = ""

            val token = session.getToken()
            if (token.isNullOrBlank()) {
                tvMsg.text = "Session expired. Login again."
                return@setOnClickListener
            }

            val title = etTitle.text.toString().trim()
            val desc = etDesc.text.toString().trim()
            val uri = pickedUri

            if (title.isBlank()) {
                tvMsg.text = "Title is required"
                return@setOnClickListener
            }
            if (uri == null) {
                tvMsg.text = "Pick a video first"
                return@setOnClickListener
            }

            scope.launch {
                btnUpload.isEnabled = false
                btnUpload.text = "Uploading..."
                try {
                    val mime = contentResolver.getType(uri) ?: "video/mp4"
                    val fileName = (getDisplayName(uri) ?: "video.mp4")

                    val body = UriRequestBody(contentResolver, uri, mime.toMediaType())
                    val videoPart = MultipartBody.Part.createFormData("video", fileName, body)

                    val res = withContext(Dispatchers.IO) {
                        api.uploadVideo(
                            auth = "Bearer $token",
                            title = title.toRequestBody("text/plain".toMediaType()),
                            description = desc.toRequestBody("text/plain".toMediaType()),
                            video = videoPart
                        )
                    }

                    tvMsg.text = res.message
                    if (res.success) finish()
                } catch (e: Exception) {
                    tvMsg.text = e.message ?: "Upload failed"
                } finally {
                    btnUpload.isEnabled = true
                    btnUpload.text = "Upload"
                }
            }
        }
    }

    private fun getDisplayName(uri: Uri): String? {
        val cursor = contentResolver.query(uri, null, null, null, null) ?: return null
        cursor.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            return if (it.moveToFirst() && nameIndex != -1) it.getString(nameIndex) else null
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
