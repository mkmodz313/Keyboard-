package com.myra.assistant.ui

import android.view.HapticFeedbackConstants
import android.view.View
import com.myra.assistant.keyboard.KbPrefs
import com.myra.assistant.keyboard.KbSound

/** Click sound (same offline sounds as the keyboard) + a small vibration for the app buttons. */
object AppFeedback {
    fun tap(v: View) {
        val c = v.context
        try {
            if (KbPrefs.sound(c)) KbSound.play(c, KbPrefs.soundId(c), KbPrefs.soundVol(c))
        } catch (e: Throwable) {
        }
        try {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        } catch (e: Throwable) {
        }
    }
}
