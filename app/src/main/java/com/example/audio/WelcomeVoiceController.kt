package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object WelcomeVoiceLauncher {
    const val WELCOME_DIALOGUE = "A very warm welcome to ZIKU PARTY!"

    private val hasLaunchedOnce = AtomicBoolean(false)
    private var activeTts: TextToSpeech? = null
    private var activeScope: CoroutineScope? = null
    private var playbackJob: Job? = null

    fun playOnceOnAppLaunch(context: Context) {
        if (!hasLaunchedOnce.compareAndSet(false, true)) return

        val appContext = context.applicationContext
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        activeScope = scope

        val spokenAlready = AtomicBoolean(false)

        var ttsInstance: TextToSpeech? = null
        try {
            ttsInstance = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val tts = ttsInstance ?: return@TextToSpeech
                    configureSweetFemaleEnglishVoice(tts)
                    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit
                        override fun onDone(utteranceId: String?) {
                            scope.launch { releaseTts() }
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            scope.launch { releaseTts() }
                        }
                        override fun onError(utteranceId: String?, errorCode: Int) {
                            scope.launch { releaseTts() }
                        }
                    })
                    playbackJob = scope.launch {
                        playSoftWelcomeChime(scope)
                        delay(320L)
                        if (spokenAlready.compareAndSet(false, true)) {
                            try {
                                tts.speak(
                                    WELCOME_DIALOGUE,
                                    TextToSpeech.QUEUE_FLUSH,
                                    null,
                                    "ziku_welcome_utterance"
                                )
                            } catch (e: Exception) {
                                Log.w("WelcomeVoice", "TTS speak failed: ${e.message}")
                                releaseTts()
                            }
                        }
                    }
                } else {
                    Log.w("WelcomeVoice", "TTS init failed with status=$status")
                    scope.launch { playSoftWelcomeChime(scope) }
                    releaseTts()
                }
            }
            activeTts = ttsInstance
        } catch (e: Exception) {
            Log.w("WelcomeVoice", "Unable to initialize TextToSpeech: ${e.message}")
            scope.launch { playSoftWelcomeChime(scope) }
        }
    }

    private fun configureSweetFemaleEnglishVoice(tts: TextToSpeech) {
        val preferredLocale = Locale.US
        val langResult = tts.setLanguage(preferredLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(Locale.ENGLISH)
        }

        try {
            val voices = tts.voices.orEmpty()
            val chosenVoice = pickFriendlyFemaleEnglishVoice(voices)
            if (chosenVoice != null) {
                tts.voice = chosenVoice
            }
        } catch (e: Exception) {
            Log.w("WelcomeVoice", "Voice selection fallback: ${e.message}")
        }

        tts.setPitch(1.14f)
        tts.setSpeechRate(0.95f)
    }

    internal fun pickFriendlyFemaleEnglishVoice(voices: Collection<Voice>): Voice? {
        val englishVoices = voices.filter {
            it.locale.language.equals("en", ignoreCase = true)
        }
        if (englishVoices.isEmpty()) return null

        val femaleHints = listOf("female", "woman", "sfg", "tpf", "iol", "iob", "samantha", "karen", "victoria", "f00")
        val maleHints = listOf("male", "man", "iom", "tpd", "iol_m", "m00", "daniel", "alex")

        return englishVoices.maxByOrNull { voice ->
            val name = voice.name.lowercase(Locale.US)
            val features = voice.features.joinToString(" ").lowercase(Locale.US)
            var score = 0
            if (voice.locale.country.equals("US", ignoreCase = true)) score += 20
            if (!voice.isNetworkConnectionRequired) score += 15
            if (voice.quality >= Voice.QUALITY_HIGH) score += 10
            if (femaleHints.any { name.contains(it) || features.contains(it) }) score += 50
            if (maleHints.any { name.contains(it) && !name.contains("female") }) score -= 40
            score
        }
    }

    private fun playSoftWelcomeChime(scope: CoroutineScope) {
        scope.launch(Dispatchers.Default) {
            var track: AudioTrack? = null
            try {
                val sampleRate = 22050
                val durationSec = 1.15
                val totalSamples = (sampleRate * durationSec).toInt()
                val pcm = ShortArray(totalSamples)

                // Soft ascending welcome harp arpeggio (C5, E5, G5, C6)
                val notesHz = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
                val noteStarts = doubleArrayOf(0.0, 0.11, 0.22, 0.34)

                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    var sample = 0.0
                    for (n in notesHz.indices) {
                        val dt = t - noteStarts[n]
                        if (dt >= 0.0) {
                            val attack = (dt / 0.025).coerceAtMost(1.0)
                            val decay = exp(-dt * 4.4)
                            sample += sin(2.0 * PI * notesHz[n] * dt) * attack * decay * 0.22
                        }
                    }
                    pcm[i] = (sample.coerceIn(-0.85, 0.85) * Short.MAX_VALUE).toInt().toShort()
                }

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                delay(1250L)
            } catch (e: Exception) {
                Log.w("WelcomeVoice", "Soft chime skipped: ${e.message}")
            } finally {
                try {
                    track?.stop()
                } catch (_: Exception) {
                }
                try {
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun releaseTts() {
        playbackJob?.cancel()
        playbackJob = null
        try {
            activeTts?.stop()
        } catch (_: Exception) {
        }
        try {
            activeTts?.shutdown()
        } catch (_: Exception) {
        }
        activeTts = null
        activeScope = null
    }
}
