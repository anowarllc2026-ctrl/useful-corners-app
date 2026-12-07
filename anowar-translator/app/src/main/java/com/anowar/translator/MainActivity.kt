package com.anowar.translator

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 36)
        }
        layout.addView(TextView(this).apply {
            text = "ANOWAR AI Translator\n\nইংরেজি নোটিফিকেশন বাংলায় অনুবাদ করতে নিচের দুইটি অনুমতি চালু করুন।"
            textSize = 20f
        })
        layout.addView(Button(this).apply {
            text = "১. Notification Access চালু করুন"
            setOnClickListener { startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")) }
        })
        layout.addView(Button(this).apply {
            text = "২. স্ক্রিনে পপআপ দেখানোর অনুমতি দিন"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                }
            }
        })
        layout.addView(TextView(this).apply {
            text = "\nগোপনীয়তা: নোটিফিকেশনে যা দেখা যায় শুধু সেটিই অনুবাদের জন্য ব্যবহৃত হবে। OTP/ব্যাংকিং মেসেজ অনুবাদ না করাই নিরাপদ।"
            textSize = 14f
        })
        setContentView(layout)
    }
}
