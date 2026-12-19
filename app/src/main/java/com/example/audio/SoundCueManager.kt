package com.example.audio

import android.media.AudioManager
import android.media.ToneGenerator

class SoundCueManager {
    private var toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 80)
    } catch (_: Throwable) {
        null
    }

    fun playCountdownTick() {
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 130) }
    }

    fun playPhaseGo() {
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 260) }
    }

    fun playRestChime() {
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 220) }
    }

    fun playWorkoutComplete() {
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_CDMA_CONFIRM, 450) }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
