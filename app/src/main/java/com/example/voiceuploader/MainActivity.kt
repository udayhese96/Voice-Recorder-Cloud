package com.example.voiceuploader

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.voiceuploader.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var selectedAudioUri: Uri? = null

    private val supabase = createSupabaseClient(
        supabaseUrl = "https://duvqsokghqmuzvemikov.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImR1dnFzb2tnaHFtdXp2ZW1pa292Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTk4MTI3NzksImV4cCI6MjA3NTM4ODc3OX0.QcZ-eeXzOa8P63QHTEKAON2V1JqNUg64wICyOtyYXxo"
    ) {
        install(Storage)
    }

    private val pickAudioLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedAudioUri = uri
            binding.tvFileName.text = queryDisplayName(uri) ?: "unknown_audio"
            binding.btnUpload.isEnabled = true
        } else {
            binding.tvFileName.text = getString(R.string.no_file_selected)
            binding.btnUpload.isEnabled = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnPick.setOnClickListener {
            pickAudioLauncher.launch("audio/*")
        }

        binding.btnUpload.setOnClickListener {
            selectedAudioUri?.let {
                lifecycleScope.launch(Dispatchers.IO) {
                    uploadFile(it)
                }
            } ?: showErrorSnackbar("No file selected.")
        }
    }

    private suspend fun uploadFile(uri: Uri) {
        // 1. Set up UI for indeterminate upload
        withContext(Dispatchers.Main) {
            binding.btnUpload.isEnabled = false
            binding.progressBar.visibility = View.VISIBLE // Just show the indeterminate bar
        }

        val fileName = queryDisplayName(uri) ?: "audio_${System.currentTimeMillis()}"
        val bucketName = "voice-uploads"

        try {
            val fileBytes = contentResolver.openInputStream(uri)?.readBytes()
            if (fileBytes == null) {
                withContext(Dispatchers.Main) { showErrorSnackbar("Failed to read file.") }
                resetUi()
                return
            }

            // 2. Use the simple, guaranteed-to-work upload function
            val path = supabase.storage.from(bucketName).upload(fileName, fileBytes, upsert = true)

            // 3. Handle success
            withContext(Dispatchers.Main) {
                showSuccessSnackbar("✅ Upload Successful! Path: $path")
                resetUi()
            }

        } catch (e: Exception) {
            // 4. Handle failure
            withContext(Dispatchers.Main) {
                showErrorSnackbar("❌ Upload Failed: ${e.message}")
                resetUi()
            }
        }
    }

    private suspend fun resetUi() {
        withContext(Dispatchers.Main) {
            binding.btnUpload.isEnabled = true
            binding.progressBar.visibility = View.GONE // Hide the bar
            binding.tvFileName.text = getString(R.string.no_file_selected)
            selectedAudioUri = null
        }
    }

    private fun showSuccessSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).apply {
            view.setBackgroundColor(Color.parseColor("#4CAF50"))
            val textView = view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
            textView.setTextColor(Color.WHITE)
            show()
        }
    }

    private fun showErrorSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).apply {
            view.setBackgroundColor(Color.parseColor("#F44336"))
            val textView = view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
            textView.setTextColor(Color.WHITE)
            show()
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1 && cursor.moveToFirst()) {
                cursor.getString(nameIndex)
            } else null
        }
    }
}
