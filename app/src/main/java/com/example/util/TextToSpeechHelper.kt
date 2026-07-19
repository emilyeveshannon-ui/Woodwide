package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

class TextToSpeechHelper(
    private val context: Context,
    private val onInitComplete: (Boolean) -> Unit
) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.US)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e("TextToSpeechHelper", "Language is not supported")
                    isReady = false
                    onInitComplete(false)
                } else {
                    isReady = true
                    onInitComplete(true)
                }
            } else {
                Log.e("TextToSpeechHelper", "TTS Initialization failed")
                isReady = false
                onInitComplete(false)
            }
        }
    }

    fun speak(text: String, onStart: () -> Unit, onFinished: () -> Unit) {
        if (!isReady || tts == null) {
            onFinished()
            return
        }

        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                onStart()
            }

            override fun onDone(utteranceId: String?) {
                onFinished()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                onFinished()
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                onFinished()
            }
        })

        val params = android.os.Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "woodwide_utterance")
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "woodwide_utterance")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.e("TextToSpeechHelper", "Error shutting down TTS", e)
        }
        tts = null
    }
}
