package com.example.myopendialer

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.io.File

class MainActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private lateinit var lvRecordings: ListView
    private var recordingFiles: List<File> = emptyList()

    private val roleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { /* Default dialer result */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnSetDefault = findViewById<Button>(R.id.btnSetDefault)
        val etPhoneNumber = findViewById<EditText>(R.id.etPhoneNumber)
        val btnCall = findViewById<Button>(R.id.btnCall)
        lvRecordings = findViewById(R.id.lvRecordings)

        btnSetDefault.setOnClickListener {
            requestPermissionsAndDefaultRole()
        }

        btnCall.setOnClickListener {
            val number = etPhoneNumber.text.toString().trim()
            if (number.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
                startActivity(intent)
            }
        }

        lvRecordings.setOnItemClickListener { _, _, position, _ ->
            playRecording(recordingFiles[position])
        }
    }

    override fun onResume() {
        super.onResume()
        loadRecordings()
    }

    private fun requestPermissionsAndDefaultRole() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.CALL_PHONE,
                Manifest.permission.READ_PHONE_STATE
            ),
            101
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            if (roleManager.isRoleAvailable(RoleManager.ROLE_DIALER) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_DIALER)
            ) {
                roleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER))
            }
        }
    }

    private fun loadRecordings() {
        val dir = File(getExternalFilesDir(Environment.DIRECTORY_RECORDINGS), "CallRecordings")
        recordingFiles = dir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
        val fileNames = recordingFiles.map { it.name }
        lvRecordings.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, fileNames)
    }

    private fun playRecording(file: File) {
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setDataSource(file.absolutePath)
            prepare()
            start()
        }
        Toast.makeText(this, "Playing: ${file.name}", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}
