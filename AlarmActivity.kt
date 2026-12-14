package com.wakeupchallenge

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class AlarmActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private lateinit var status: TextView
    private val speech = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val words = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.lowercase(Locale.ROOT).orEmpty()
        if (words.contains("ready") || words.contains("ready") || words.contains("சரி") || words.contains("வந்துட்டேன்")) {
            status.text = "Voice mission complete! Jump mission start."
            startActivity(Intent(this, JumpChallengeActivity::class.java))
        } else {
            status.text = "Answer not recognised. Try saying 'Ready' or 'சரி'."
            speak("Try again. Say ready, or sari.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        tts = TextToSpeech(this, this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(36, 80, 36, 36); setBackgroundColor(0xFF10111A.toInt())
        }
        status = TextView(this).apply { text = "GET UP!"; textSize = 28f; setTextColor(-1) }
        layout.addView(status)
        layout.addView(Button(this).apply { text = "TAP TO ANSWER BY VOICE"; setOnClickListener { askByVoice() } })
        layout.addView(Button(this).apply { text = "Start jump mission"; setOnClickListener { startActivity(Intent(this@AlarmActivity, JumpChallengeActivity::class.java)) } })
        setContentView(layout)
    }
    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts?.language = Locale("ta", "IN")
            speak("Good morning! Ezhundhuru. Naan kekkura kelvikku vaayaala badhil sollu. Ready?")
        }
    }
    private fun speak(text: String) { tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "wake_prompt") }
    private fun askByVoice() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) { status.text = "Speech recognition unavailable. Use jump mission."; return }
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ta-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say READY / SARI")
        }
        speech.launch(i)
    }
    override fun onDestroy() { tts?.stop(); tts?.shutdown(); super.onDestroy() }
}
