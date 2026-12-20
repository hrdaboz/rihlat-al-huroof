package com.rihlat.huroof

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Safe diagnostic screen shown only if an unexpected runtime error occurs,
 * preventing silent crashes and making it effortless to copy & report the exact stack trace.
 */
class CrashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val details = intent.getStringExtra(EXTRA_ERROR) ?: "Unknown error"

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(40, 80, 40, 40)
        }

        val title = TextView(this).apply {
            text = "حدث خطأ أثناء تشغيل التطبيق"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#FACC15"))
            gravity = Gravity.CENTER
        }
        root.addView(title)

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }
        val copyBtn = Button(this).apply {
            text = "نسخ تفاصيل الخطأ"
            setOnClickListener {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("RihlatCrash", details))
                Toast.makeText(this@CrashActivity, "تم نسخ التقرير", Toast.LENGTH_SHORT).show()
            }
        }
        val restartBtn = Button(this).apply {
            text = "إعادة التشغيل"
            setOnClickListener {
                val i = Intent(this@CrashActivity, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
                startActivity(i)
                finish()
            }
        }
        btnRow.addView(copyBtn)
        btnRow.addView(restartBtn)
        root.addView(btnRow)

        val scroll = ScrollView(this)
        val msg = TextView(this).apply {
            text = details
            textSize = 12f
            setTextColor(Color.WHITE)
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
        }
        scroll.addView(msg)
        root.addView(scroll)

        setContentView(root)
    }

    companion object {
        const val EXTRA_ERROR = "extra_error"
    }
}
