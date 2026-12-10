package com.myra.assistant.keyboard

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat

/**
 * Voice typing (added): the user speaks, the words are written automatically.
 * Wraps Android's SpeechRecognizer and keeps listening round after round (continuous dictation)
 * until the user stops it. Always used from the main thread.
 */
class KbVoice(private val ctx: Context, private val cb: Callback) {

    interface Callback {
        /** The microphone is open - the user can speak now. */
        fun onListening()
        /** Live words while the user is still speaking. */
        fun onPartial(text: String)
        /** A finished sentence / phrase. */
        fun onFinal(text: String)
        /** Voice loudness 0..1 (for the mic animation). */
        fun onLevel(level: Float)
        /** Dictation has fully stopped. message = reason to show (or null when the user stopped it). */
        fun onStopped(message: String?)
        /** RECORD_AUDIO permission is missing. */
        fun onNeedPermission()
    }

    companion object {
        /** Set by the keyboard; called by VoicePermissionActivity when the user answered the permission dialog. */
        @JvmField var permissionListener: ((Boolean) -> Unit)? = null

        fun hasPermission(c: Context): Boolean =
            ContextCompat.checkSelfPermission(c, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

        /** Keyboard language id -> speech recognition language tag. */
        val tags: Map<String, String> = mapOf(
            "ur" to "ur-PK", "en" to "en-US", "hi" to "hi-IN", "ar" to "ar-SA", "fa" to "fa-IR",
            "pa" to "pa-IN", "bn" to "bn-BD", "gu" to "gu-IN", "mr" to "mr-IN", "ta" to "ta-IN",
            "te" to "te-IN", "kn" to "kn-IN", "ml" to "ml-IN", "tr" to "tr-TR", "ru" to "ru-RU",
            "es" to "es-ES", "fr" to "fr-FR", "de" to "de-DE", "pt" to "pt-BR", "it" to "it-IT", "id" to "id-ID"
        )
    }

    private val main = Handler(Looper.getMainLooper())
    private var rec: SpeechRecognizer? = null
    private var tag = "ur-PK"
    private var running = false
    private var lastPartial = ""
    private var idleRounds = 0
    private var errRounds = 0

    /** True while the user wants dictation (the mic is "on"). */
    var active = false
        private set

    private val nextRound = Runnable { if (active) begin() }
    private val stopGuard = Runnable { if (!active && running) finishStop(null) }

    fun start(langTag: String) {
        if (!hasPermission(ctx)) {
            cb.onNeedPermission()
            return
        }
        val ok = try { SpeechRecognizer.isRecognitionAvailable(ctx) } catch (e: Throwable) { false }
        if (!ok) {
            cb.onStopped("Speech service nahi mili. Phone me Google app ko update / enable karein.")
            return
        }
        tag = langTag
        active = true
        idleRounds = 0
        errRounds = 0
        main.removeCallbacks(nextRound)
        begin()
    }

    /** Change the language while listening (restarts the microphone). */
    fun setLanguage(langTag: String) {
        tag = langTag
        if (active) {
            main.removeCallbacks(nextRound)
            killRecognizer()
            running = false
            flushPartial()
            main.postDelayed(nextRound, 250)
        }
    }

    /** User pressed stop: what was already spoken is still written. */
    fun stop() {
        if (!active) return
        active = false
        main.removeCallbacks(nextRound)
        if (running) {
            try { rec?.stopListening() } catch (e: Throwable) { }
            main.postDelayed(stopGuard, 1800)
        } else {
            finishStop(null)
        }
    }

    fun destroy() {
        active = false
        running = false
        main.removeCallbacks(nextRound)
        main.removeCallbacks(stopGuard)
        killRecognizer()
    }

    // ------------------------------------------------------------------ internals
    private fun killRecognizer() {
        val r = rec
        rec = null
        if (r != null) {
            try { r.setRecognitionListener(null) } catch (e: Throwable) { }
            try { r.cancel() } catch (e: Throwable) { }
            main.post { try { r.destroy() } catch (e: Throwable) { } }
        }
    }

    private fun begin() {
        if (!active) return
        killRecognizer()
        lastPartial = ""
        val r = try { SpeechRecognizer.createSpeechRecognizer(ctx) } catch (e: Throwable) { null }
        if (r == null) {
            finishStop("Voice start nahi ho saka")
            return
        }
        rec = r
        r.setRecognitionListener(listener)
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, tag)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, tag)
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        i.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, ctx.packageName)
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
        try {
            running = true
            r.startListening(i)
        } catch (e: Throwable) {
            running = false
            finishStop("Voice start nahi ho saka")
        }
    }

    /** Whatever was heard but not yet finished is written as final text. */
    private fun flushPartial() {
        val t = lastPartial
        lastPartial = ""
        if (t.isNotBlank()) cb.onFinal(t)
    }

    private fun finishStop(message: String?) {
        active = false
        running = false
        main.removeCallbacks(nextRound)
        main.removeCallbacks(stopGuard)
        flushPartial()
        killRecognizer()
        cb.onStopped(message)
    }

    private fun after(delayMs: Long) {
        running = false
        if (active) main.postDelayed(nextRound, delayMs) else finishStop(null)
    }

    private fun first(b: Bundle?): String {
        val l = b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        return if (l != null && l.isNotEmpty()) (l[0] ?: "").trim() else ""
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) { cb.onListening() }
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {
            cb.onLevel(((rmsdB + 2f) / 12f).coerceIn(0f, 1f))
        }
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onEvent(eventType: Int, params: Bundle?) {}

        override fun onPartialResults(partialResults: Bundle?) {
            val t = first(partialResults)
            if (t.isNotEmpty()) {
                lastPartial = t
                idleRounds = 0
                errRounds = 0
                cb.onPartial(t)
            }
        }

        override fun onResults(results: Bundle?) {
            val t = first(results)
            lastPartial = ""
            if (t.isNotEmpty()) {
                idleRounds = 0
                errRounds = 0
                cb.onFinal(t)
            } else {
                idleRounds++
            }
            if (active && idleRounds >= 3) {
                finishStop("Awaaz nahi aayi - mic dobara dabayein")
            } else {
                after(250)
            }
        }

        override fun onError(error: Int) {
            when (error) {
                SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                    if (lastPartial.isNotBlank()) {
                        flushPartial()
                        idleRounds = 0
                    } else {
                        idleRounds++
                    }
                    if (active && idleRounds >= 3) finishStop("Awaaz nahi aayi - mic dobara dabayein")
                    else after(250)
                }
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                    errRounds++
                    if (active && errRounds >= 4) finishStop("Voice service busy hai, thori der baad try karein")
                    else after(700)
                }
                SpeechRecognizer.ERROR_CLIENT -> {
                    errRounds++
                    if (active && errRounds >= 4) finishStop("Voice band ho gaya, mic dobara dabayein")
                    else after(400)
                }
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                    finishStop(null)
                    cb.onNeedPermission()
                }
                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                    finishStop("Internet check karein (voice typing ke liye net chahiye)")
                SpeechRecognizer.ERROR_AUDIO ->
                    finishStop("Microphone use nahi ho paya (koi aur app mic use kar rahi hai?)")
                SpeechRecognizer.ERROR_SERVER ->
                    finishStop("Voice server error, dobara try karein")
                else ->
                    finishStop("Voice error ($error), dobara try karein")
            }
        }
    }
}
