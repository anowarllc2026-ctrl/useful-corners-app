package com.anowar.translator

import android.app.Notification
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions

class MessageListener : NotificationListenerService() {
    private var translator = Translation.getClient(
        TranslatorOptions.Builder()
            .setSourceLanguage(com.google.mlkit.nl.translate.TranslateLanguage.ENGLISH)
            .setTargetLanguage(com.google.mlkit.nl.translate.TranslateLanguage.BENGALI)
            .build()
    )
    private var modelReady = false
    private var windowManager: WindowManager? = null
    private var popup: TextView? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        translator.downloadModelIfNeeded(DownloadConditions.Builder().build())
            .addOnSuccessListener { modelReady = true }
            .addOnFailureListener { modelReady = false }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (!modelReady) return
        if (sbn.packageName == packageName) return
        val extras = sbn.notification.extras ?: return
        val message = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (message.isBlank() || message.length < 2) return
        if (!message.any { it in 'A'..'Z' || it in 'a'..'z' }) return

        // Avoid translating one-time codes and sensitive financial/security notifications.
        val sensitive = Regex(
            "\\b(otp|one[- ]time password|verification code|security code|password|passcode|bank|banking|credit card|debit card|account balance|transaction|payment|\$)\\b",
            RegexOption.IGNORE_CASE
        )
        if (sensitive.containsMatchIn(message)) return

        translator.translate(message)
            .addOnSuccessListener { translated -> showPopup(message, translated) }
    }

    private fun showPopup(original: String, translated: String) {
        if (!android.provider.Settings.canDrawOverlays(this)) return
        runCatching {
            popup?.let { windowManager?.removeView(it) }
            val view = TextView(this).apply {
                text = "বাংলা অনুবাদ\n$translated\n\nমূল: $original\n\nবন্ধ করতে ট্যাপ করুন"
                textSize = 16f
                setTextColor(0xFF172B24.toInt())
                setBackgroundColor(0xFFF4FFF8.toInt())
                setPadding(28, 24, 28, 24)
                setOnClickListener {
                    runCatching { windowManager?.removeView(this) }
                    popup = null
                }
            }
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.TOP; y = 90 }
            windowManager?.addView(view, params)
            popup = view
        }
    }

    override fun onDestroy() {
        popup?.let { runCatching { windowManager?.removeView(it) } }
        translator.close()
        super.onDestroy()
    }
}
