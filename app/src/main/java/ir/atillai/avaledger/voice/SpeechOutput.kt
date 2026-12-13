package ir.atillai.avaledger.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Persian spoken replies. Falls back silently if no fa voice is installed. */
class SpeechOutput(context: Context) {
    private var ready = false
    private val tts = TextToSpeech(context) { status ->
        if (status == TextToSpeech.SUCCESS) ready = true
    }
    fun speak(text: String) {
        if (!ready) return
        tts.language = Locale("fa", "IR")
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "avaledger")
    }
}
