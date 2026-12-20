package com.example.myopendialer

import android.telecom.Call
import android.telecom.VideoProfile

object CallManager {
    var currentCall: Call? = null
    var onCallStateChanged: ((Int) -> Unit)? = null

    fun answer() {
        currentCall?.answer(VideoProfile.STATE_AUDIO_ONLY)
    }

    fun hangup() {
        currentCall?.disconnect()
    }
}
