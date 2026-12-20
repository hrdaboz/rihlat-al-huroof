package com.rihlat.huroof.core.engines

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.SoundPool
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import com.rihlat.huroof.core.model.AudioSpeed
import java.util.Locale

/**
 * Multi-channel Audio & Phonics Engine:
 * 1. Voice / Phonics channel:
 *    - Automatically plays studio recordings placed in res/raw/<name>.m4a (zero code change!).
 *    - Falls back cleanly to Arabic TextToSpeech when a studio recording is not yet bundled.
 * 2. SFX & Praise channel (clean short feedback sounds, zero harsh buzzers, independent toggle).
 * 3. Optional ambience: OFF by default (calm focus, zero intrusive background music).
 * 4. Haptics channel: tactile child feedback, independent toggle.
 *
 * Strictly prevents overlapping speech and pauses cleanly when app goes to background.
 */
class AudioEngine(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var activePlayer: MediaPlayer? = null
    private var currentSpeed: AudioSpeed = AudioSpeed.SLOW
    private var sfxEnabled: Boolean = true
    private var hapticsEnabled: Boolean = true
    private var autoReadEnabled: Boolean = true

    private val soundPool: SoundPool? = try {
        SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    } catch (_: Throwable) {
        null
    }

    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 45)
    } catch (_: Throwable) {
        null
    }

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val arSa = Locale("ar", "SA")
                    val res = tts?.setLanguage(arSa)
                    if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts?.setLanguage(Locale("ar"))
                    }
                    tts?.setSpeechRate(currentSpeed.rate)
                    tts?.setPitch(1.06f)
                    ttsReady = true
                }
            }
        } catch (_: Exception) {
            ttsReady = false
        }
    }

    fun updateSettings(
        speed: AudioSpeed,
        sfxEnabled: Boolean,
        autoReadEnabled: Boolean,
        hapticsEnabled: Boolean
    ) {
        this.currentSpeed = speed
        this.sfxEnabled = sfxEnabled
        this.autoReadEnabled = autoReadEnabled
        this.hapticsEnabled = hapticsEnabled
        tts?.setSpeechRate(speed.rate)
    }

    fun speakIfAuto(text: String, rawResName: String? = null) {
        if (!autoReadEnabled) return
        if (rawResName != null) playRawOrSpeak(rawResName, text) else speak(text)
    }

    /**
     * Zero-code studio recording drop-in:
     * Place e.g. `res/raw/letter_alif.m4a` and it plays automatically with pitch-safe speed!
     * Otherwise falls back smoothly to Arabic TTS.
     */
    fun playRawOrSpeak(rawResName: String, fallbackSpeech: String) {
        stopSpeech()
        val resId = try {
            context.resources.getIdentifier(rawResName, "raw", context.packageName)
        } catch (_: Exception) {
            0
        }
        if (resId != 0) {
            try {
                val player = MediaPlayer.create(context.applicationContext, resId)
                if (player != null) {
                    activePlayer = player
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        player.playbackParams = PlaybackParams().setSpeed(currentSpeed.rate)
                    }
                    player.setOnCompletionListener {
                        it.release()
                        if (activePlayer === it) activePlayer = null
                    }
                    player.start()
                    return
                }
            } catch (_: Exception) {
                releaseActivePlayer()
            }
        }
        speak(fallbackSpeech)
    }

    fun speak(text: String) {
        stopSpeech()
        if (!ttsReady) return
        try {
            tts?.setSpeechRate(currentSpeed.rate)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "rihlat_${System.currentTimeMillis()}")
        } catch (_: Exception) {
        }
    }

    fun stopSpeech() {
        releaseActivePlayer()
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    private fun releaseActivePlayer() {
        try {
            activePlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            activePlayer?.release()
        } catch (_: Exception) {
        }
        activePlayer = null
    }

    fun playTapSfx() {
        if (sfxEnabled) {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 35)
            } catch (_: Exception) {
            }
        }
        vibrateLight()
    }

    fun playStarChime(starIndex: Int = 1) {
        if (sfxEnabled) {
            val tone = when (starIndex) {
                1 -> ToneGenerator.TONE_DTMF_1
                2 -> ToneGenerator.TONE_DTMF_5
                else -> ToneGenerator.TONE_DTMF_9
            }
            try {
                toneGenerator?.startTone(tone, 90)
            } catch (_: Exception) {
            }
        }
        vibrateMedium()
    }

    fun playGentleRetry() {
        if (sfxEnabled) {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 70)
            } catch (_: Exception) {
            }
        }
    }

    fun playVictoryPraise(letterName: String) {
        if (sfxEnabled) {
            playStarChime(3)
        }
        val phrases = listOf(
            "أَحْسَنْتَ يَا بَطَل! لَقَدْ أَضَأْتَ النُّجُومَ!",
            "مُمْتَاز! كَتَبْتَ حَرْفَ $letterName بِشَكْلٍ رَائِع!",
            "رَائِعٌ جِدًّا! هَيَّا نَنْتَقِلُ لِلْمُغَامَرَةِ التَّالِيَةِ!"
        )
        playRawOrSpeak("praise_victory", phrases.random())
    }

    private fun vibrateLight() {
        if (!hapticsEnabled) return
        triggerVibration(18L, 80)
    }

    private fun vibrateMedium() {
        if (!hapticsEnabled) return
        triggerVibration(35L, 140)
    }

    private fun triggerVibration(durationMs: Long, amplitude: Int) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                }
            }
        } catch (_: Exception) {
        }
    }

    fun onPause() {
        stopSpeech()
    }

    fun release() {
        try {
            releaseActivePlayer()
            tts?.stop()
            tts?.shutdown()
            soundPool?.release()
            toneGenerator?.release()
        } catch (_: Exception) {
        }
    }
}
