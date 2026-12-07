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
import java.util.Locale

class MessageListener : NotificationListenerService() {
    private var translator = Translation.getClient(
        TranslatorOptions.Builder()
            .setSourceLanguage(com.google.mlkit.nl.translate.TranslateLanguage.ENGLISH)
            .setTargetLanguage(com.google.mlkit.nl.translate.TranslateLanguage.BENGALI)
            .build()
    )
    private var windowManager: WindowManager? = null
    private var popup: TextView? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        translator.downloadModelIfNeeded(DownloadConditions.Builder().build())
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val message = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (message.isBlank() || message.length < 2) return
        if (sbn.packageName == packageName) return
        if (!message.any { it in 'A'..'Z' || it in 'a'..'z' }) return
        if (message.contains(Regex("\\b(OTP|one[- ]time password|verification code)\\b", RegexOption.IGNORE_CASE))) return

        translator.translate(message)
            .addOnSuccessListener { translated ->
                showPopup(title, message, translated)
            }
    }

    private fun showPopup(title: String, original: String, translated: String) {
        if (!android.provider.Settings.canDrawOverlays(this)) return
        runCatching {
            popup?.let { windowManager?.removeView(it) }
            val view = TextView(this).apply {
                text = "বাংলা অনুবাদ\n$translated\n\nমূল: $original\n\nবন্ধ করতে ট্যাপ করুন"
                textSize = 16f
                setTextColor(0xFF172B24.toInt())
                setBackgroundColor(0xFFF4FFF8.toInt())
                setPadding(28, 24, 28, 24)
                setOnClickListener { windowManager?.removeView(this); popup = null }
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
