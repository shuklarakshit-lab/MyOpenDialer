package com.example.myopendialer

import android.accessibilityservice.AccessibilityService
import android.media.MediaRecorder
import android.os.Build
import android.os.Environment
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class CallRecorderService : AccessibilityService() {

    private var mediaRecorder: MediaRecorder? = null
    private var isRecording = false

    companion object {
        var instance: CallRecorderService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.d("CallRecorder", "Accessibility Service Connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Triggered directly by MyInCallService
    }

    override fun onInterrupt() {}

    fun startRecording(phoneNumber: String) {
        if (isRecording) return

        try {
            val dir = File(getExternalFilesDir(Environment.DIRECTORY_RECORDINGS), "CallRecordings")
            if (!dir.exists()) dir.mkdirs()

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val safeNumber = phoneNumber.replace(Regex("[^0-9+]"), "")
            val outputFile = File(dir, "CALL_${safeNumber}_$timestamp.m4a")

            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            mediaRecorder?.apply {
                setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }
            isRecording = true
            Log.d("CallRecorder", "Recording started: ${outputFile.absolutePath}")
        } catch (e: Exception) {
            Log.e("CallRecorder", "Failed to start recording: ${e.message}")
            stopRecording()
        }
    }

    fun stopRecording() {
        if (!isRecording) return
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            Log.e("CallRecorder", "Error stopping recording: ${e.message}")
        } finally {
            mediaRecorder = null
            isRecording = false
            Log.d("CallRecorder", "Recording stopped")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRecording()
        instance = null
    }
}
