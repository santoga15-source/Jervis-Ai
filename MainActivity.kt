package com.example.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var tts: TextToSpeech
    private val speechRequest = 42
    private val permissionRequest = 7

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 48, 32, 48)
            setBackgroundColor(Color.rgb(18, 8, 12))
        }
        val title = TextView(this).apply {
            text = "J A R V I S"
            textSize = 32f
            setTextColor(Color.rgb(255, 55, 75))
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "তোমার AI সহকারী প্রস্তুত"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 36, 0, 36)
        }
        val listen = Button(this).apply {
            text = "কথা বলুন"
            setOnClickListener { requestMicAndListen() }
        }
        layout.addView(title)
        layout.addView(status)
        layout.addView(listen)
        setContentView(layout)
    }

    private fun requestMicAndListen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), permissionRequest)
        } else listen()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == permissionRequest && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) listen()
    }

    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "JARVIS-কে কিছু বলুন")
        }
        try {
            status.text = "শুনছি..."
            startActivityForResult(intent, speechRequest)
        } catch (_: Exception) {
            status.text = "Speech Recognition service পাওয়া যাচ্ছে না"
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == speechRequest && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            val answer = replyTo(spoken)
            status.text = "তুমি বলেছ: $spoken\n\n$answer"
            speak(answer)
        }
    }

    private fun replyTo(text: String): String {
        val q = text.lowercase(Locale.ROOT)
        return when {
            "hello" in q || "হ্যালো" in q || "জার্ভিস" in q ->
                "জি, আমি শুনছি। কী সাহায্য করতে পারি?"
            "time" in q || "সময়" in q || "কটা বাজে" in q ->
                "এখন সময় " + java.text.SimpleDateFormat("h:mm a", Locale.getDefault()).format(java.util.Date())
            "তোমার নাম" in q || "your name" in q -> "আমার নাম JARVIS।"
            else -> "তোমার কথা শুনেছি। পরের আপডেটে Gemma AI Brain যুক্ত করা হবে।"
        }
    }

    private fun speak(text: String) {
        if (::tts.isInitialized) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) tts.language = Locale("bn", "BD")
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
