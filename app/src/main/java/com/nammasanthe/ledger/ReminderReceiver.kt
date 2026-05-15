package com.nammasanthe.ledger

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val channelId = "namma_santhe_reminders"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "Payment reminders", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }

        val customer = intent.getStringExtra("customer") ?: "Customer"
        val amount = intent.getStringExtra("amount") ?: ""
        val phone = intent.getStringExtra("phone").orEmpty()
        val message = intent.getStringExtra("message") ?: "Namaskara $customer, your Namma Santhe balance is $amount. Please pay when possible."
        val schedule = intent.getStringExtra("schedule") ?: "Reminder"
        val openIntent = if (phone.isNotBlank()) {
            Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91$phone?text=${Uri.encode(message)}")).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        } else {
            Intent(context, MainActivity::class.java)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            customer.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (Build.VERSION.SDK_INT >= 26) {
            android.app.Notification.Builder(context, channelId)
        } else {
            android.app.Notification.Builder(context)
        }

        val notification = builder
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("Namma Santhe WhatsApp reminder")
            .setContentText("$schedule: $customer balance $amount. Tap to send.")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(customer.hashCode(), notification)
    }
}
