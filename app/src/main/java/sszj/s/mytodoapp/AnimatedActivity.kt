package sszj.s.mytodoapp

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import java.util.Locale

class AnimatedActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var characterAnimationView: LottieAnimationView
    private lateinit var speechBubbleTextView: TextView
    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_animated)

        characterAnimationView = findViewById(R.id.character_animation_view)
        speechBubbleTextView = findViewById(R.id.speech_bubble_text_view)

        tts = TextToSpeech(this, this)

        characterAnimationView.visibility = View.VISIBLE
        characterAnimationView.playAnimation()

        characterAnimationView.setOnClickListener {
            if (!tts.isSpeaking) {
                onCharacterClicked()
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {

            } else {
                setMaleVoice()

                tts.setPitch(1.8f)

                setUtteranceProgressListener()
                speakWithBubble("Hello, how are you today?")
            }
        } else {
            // Handle TTS initialization failure
        }
    }

    private fun setMaleVoice() {
        val voices: Set<Voice> = tts.voices
        for (voice in voices) {
            val features = voice.features
            if (features != null && features.contains("male")) {
                tts.setVoice(voice)
                break
            }
        }
    }

    private fun setUtteranceProgressListener() {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                runOnUiThread {
                    speechBubbleTextView.visibility = View.VISIBLE
                }
            }

            override fun onDone(utteranceId: String?) {
                runOnUiThread {
                    speechBubbleTextView.visibility = View.GONE
                }
            }

            override fun onError(utteranceId: String?) {
                runOnUiThread {
                    speechBubbleTextView.visibility = View.GONE
                }
            }
        })
    }

    private fun speakWithBubble(text: String) {
        speechBubbleTextView.text = text
        val params = Bundle()
        params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "speech_bubble_id")
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, "speech_bubble_id")
    }

    private fun onCharacterClicked() {
        val newText = "I am happy to see you. How can I help?"
        speakWithBubble(newText)
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}