package ir.atillai.avaledger.voice

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity

/** Persian speech input via the device recognizer (fa-IR).
 *  Fully-offline builds swap this for an on-device ASR model slot. */
class SpeechInput(activity: ComponentActivity, private val onText: (String) -> Unit) {
    private val launcher = activity.registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val texts = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            texts?.firstOrNull()?.let(onText)
        }
    }
    fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "فرمان مالی را بگویید")
        }
        launcher.launch(intent)
    }
}
