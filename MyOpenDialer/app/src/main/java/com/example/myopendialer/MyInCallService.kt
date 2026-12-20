package com.example.myopendialer

import android.content.Intent
import android.telecom.Call
import android.telecom.InCallService

class MyInCallService : InCallService() {

    private val callCallback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            super.onStateChanged(call, state)
            CallManager.onCallStateChanged?.invoke(state)
            val number = call.details.handle?.schemeSpecificPart ?: "Unknown"

            when (state) {
                Call.STATE_ACTIVE -> CallRecorderService.instance?.startRecording(number)
                Call.STATE_DISCONNECTED -> CallRecorderService.instance?.stopRecording()
            }
        }
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        CallManager.currentCall = call
        call.registerCallback(callCallback)

        val intent = Intent(this, CallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(intent)
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        call.unregisterCallback(callCallback)
        CallRecorderService.instance?.stopRecording()
        CallManager.currentCall = null
    }
}
