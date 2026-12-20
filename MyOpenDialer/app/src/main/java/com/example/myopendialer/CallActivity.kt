package com.example.myopendialer

import android.content.Context
import android.media.AudioManager
import android.os.Bundle
import android.telecom.Call
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CallActivity : AppCompatActivity() {

    private var isSpeakerOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_call)

        val tvNumber = findViewById<TextView>(R.id.tvCallerNumber)
        val tvState = findViewById<TextView>(R.id.tvCallState)
        val btnAnswer = findViewById<Button>(R.id.btnAnswer)
        val btnHangup = findViewById<Button>(R.id.btnHangup)
        val btnSpeaker = findViewById<Button>(R.id.btnSpeaker)

        val call = CallManager.currentCall
        tvNumber.text = call?.details?.handle?.schemeSpecificPart ?: "Unknown"

        fun updateUI(state: Int) {
            runOnUiThread {
                when (state) {
                    Call.STATE_RINGING -> {
                        tvState.text = "Incoming Call..."
                        btnAnswer.visibility = View.VISIBLE
                    }
                    Call.STATE_DIALING -> {
                        tvState.text = "Dialing..."
                        btnAnswer.visibility = View.GONE
                    }
                    Call.STATE_ACTIVE -> {
                        tvState.text = "Active (Recording...)"
                        btnAnswer.visibility = View.GONE
                    }
                    Call.STATE_DISCONNECTED -> {
                        tvState.text = "Call Ended"
                        finish()
                    }
                }
            }
        }

        call?.let { updateUI(it.state) }
        CallManager.onCallStateChanged = { state -> updateUI(state) }

        btnAnswer.setOnClickListener { CallManager.answer() }
        btnHangup.setOnClickListener { CallManager.hangup() }

        btnSpeaker.setOnClickListener {
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            isSpeakerOn = !isSpeakerOn
            @Suppress("DEPRECATION")
            audioManager.isSpeakerphoneOn = isSpeakerOn
            btnSpeaker.text = if (isSpeakerOn) "Speaker: ON" else "Speaker: OFF"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        CallManager.onCallStateChanged = null
    }
}
