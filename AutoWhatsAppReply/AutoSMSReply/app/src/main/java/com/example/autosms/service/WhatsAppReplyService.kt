package com.example.autosms.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat

object WhatsAppReplyService {

    private const val CHANNEL_ID = "whatsapp_reply_channel"
    private const val NOTIFICATION_ID = 1001

    fun openWhatsApp(context: Context, phoneNumber: String, message: String) {
        val normalizedNumber = normalizeIsraeliNumber(phoneNumber)
        val uri = Uri.parse("https://wa.me/$normalizedNumber?text=${Uri.encode(message)}")

        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val opened = tryOpenActivity(context, intent)
        if (!opened) {
            showNotification(context, phoneNumber, intent)
        }
    }

    private fun tryOpenActivity(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.w("WhatsAppReply", "Cannot open Activity directly: ${e.message}")
            false
        }
    }

    private fun showNotification(context: Context, phoneNumber: String, whatsappIntent: Intent) {
        createNotificationChannel(context)

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            whatsappIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = androidx.core.app.NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.sym_call_missed)
            .setContentTitle("שיחה שלא נענתה")
            .setContentText("לחץ לשליחת הודעת WhatsApp ל־$phoneNumber")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "WhatsApp Reply",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "התראות לשליחת הודעת WhatsApp לשיחות שלא נענו"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun normalizeIsraeliNumber(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return when {
            digits.startsWith("972") -> digits
            digits.startsWith("0")   -> "972" + digits.substring(1)
            else                     -> "972$digits"
        }
    }
}
