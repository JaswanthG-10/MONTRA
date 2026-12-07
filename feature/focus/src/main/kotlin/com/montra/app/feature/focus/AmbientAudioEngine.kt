package com.montra.app.feature.focus

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

enum class AmbientSound(val label: String) {
    NONE("Silent"),
    RAIN("Soft Rain"),
    OCEAN("Ocean Waves"),
    FOREST("Forest Breeze"),
    FIREPLACE("Fireplace"),
    WHITE_NOISE("White Noise"),
    BROWN_NOISE("Brown Noise")
}

/**
 * Self-contained royalty-free procedural ambient sound synthesizer using Android AudioTrack.
 * Generates seamless filtered acoustic noise & wave envelopes completely offline with zero external audio assets.
 */
class AmbientAudioEngine {
    @Volatile private var running = false
    @Volatile private var volume = 0.55f
    @Volatile private var currentSound = AmbientSound.NONE
    private var workerThread: Thread? = null

    fun setSound(sound: AmbientSound, gain: Float) {
        volume = gain.coerceIn(0f, 1f)
        if (sound == AmbientSound.NONE) {
            stop()
            return
        }
        if (running && currentSound == sound) return
        stop()
        currentSound = sound
        startLoop(sound)
    }

    fun setVolume(gain: Float) {
        volume = gain.coerceIn(0f, 1f)
    }

    fun stop() {
        running = false
        workerThread?.interrupt()
        workerThread = null
        currentSound = AmbientSound.NONE
    }

    private fun startLoop(sound: AmbientSound) {
        running = true
        workerThread = Thread({
            val sampleRate = 22_050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            val buffer = ShortArray(minBuf / 2)
            var brown = 0.0
            var lp = 0.0
            var phase = 0.0
            var crackleEnv = 0.0

            try {
                track.play()
                while (running && !Thread.currentThread().isInterrupted) {
                    val v = volume
                    for (i in buffer.indices) {
                        val white = Random.nextDouble(-1.0, 1.0)
                        val sample = when (sound) {
                            AmbientSound.WHITE_NOISE -> {
                                lp = lp * 0.65 + white * 0.35
                                lp * 0.35
                            }
                            AmbientSound.BROWN_NOISE -> {
                                brown = (brown + 0.03 * white).coerceIn(-1.0, 1.0)
                                brown * 0.55
                            }
                            AmbientSound.RAIN -> {
                                lp = lp * 0.80 + white * 0.20
                                val droplet = if (Random.nextInt(900) == 0) white * 0.35 else 0.0
                                (lp * 0.45 + droplet).coerceIn(-1.0, 1.0)
                            }
                            AmbientSound.OCEAN -> {
                                phase += (2.0 * PI * 0.11) / sampleRate
                                val swell = 0.35 + 0.65 * ((sin(phase) + 1.0) * 0.5)
                                brown = (brown + 0.04 * white).coerceIn(-1.0, 1.0)
                                (brown * swell * 0.65).coerceIn(-1.0, 1.0)
                            }
                            AmbientSound.FOREST -> {
                                phase += (2.0 * PI * 0.18) / sampleRate
                                val breeze = 0.45 + 0.55 * ((sin(phase) + 1.0) * 0.5)
                                lp = lp * 0.88 + white * 0.12
                                (lp * breeze * 0.5).coerceIn(-1.0, 1.0)
                            }
                            AmbientSound.FIREPLACE -> {
                                // Warm low hearth rumble paired with occasional crisp wood crackles
                                brown = (brown + 0.025 * white).coerceIn(-1.0, 1.0)
                                if (Random.nextInt(2600) == 0) {
                                    crackleEnv = 0.45 + Random.nextDouble(0.35)
                                } else {
                                    crackleEnv *= 0.992
                                }
                                val crackle = white * crackleEnv * 0.48
                                (brown * 0.42 + crackle).coerceIn(-1.0, 1.0)
                            }
                            AmbientSound.NONE -> 0.0
                        }
                        buffer[i] = (sample * v * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (_: Throwable) {
                // Stop gracefully on interrupt/release
            } finally {
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }, "MontraAmbientAudio").apply { start() }
    }
}
