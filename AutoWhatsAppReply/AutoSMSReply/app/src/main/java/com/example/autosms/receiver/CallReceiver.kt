package com.example.autosms.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import com.example.autosms.service.WhatsAppReplyService

class CallReceiver : BroadcastReceiver() {

    private var lastNumber: String? = null
    private var lastState: String? = null

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return

        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
        val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

        if (state == TelephonyManager.EXTRA_STATE_RINGING && !incomingNumber.isNullOrEmpty()) {
            lastNumber = incomingNumber
            lastState = state
            return
        }

        if (state == TelephonyManager.EXTRA_STATE_OFFHOOK) {
            lastState = state
            return
        }

        if (state == TelephonyManager.EXTRA_STATE_IDLE &&
            lastState == TelephonyManager.EXTRA_STATE_RINGING) {

            val missedNumber = lastNumber
            lastNumber = null
            lastState = null

            if (!missedNumber.isNullOrEmpty()) {
                val prefs = context.getSharedPreferences("autosms_prefs", Context.MODE_PRIVATE)
                val isEnabled = prefs.getBoolean("enabled", false)
                val message = prefs.getString("message", "") ?: ""

                if (isEnabled && message.isNotBlank()) {
                    WhatsAppReplyService.openWhatsApp(context, missedNumber, message)
                }
            }
        } else {
            lastNumber = null
            lastState = null
        }
    }
}
