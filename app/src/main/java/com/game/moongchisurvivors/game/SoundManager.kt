package com.game.moongchisurvivors.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin

class SoundManager {
    private val sampleRate = 22050
    private val TAU = (PI * 2).toFloat()

    fun playShoot() = playTone(880f, 0.06f, 0.08f)
    fun playHit() = playTone(220f, 0.08f, 0.06f)
    fun playPlayerHit() = playTone(110f, 0.15f, 0.12f)
    fun playEnemyDie() = playNoise(0.04f, 0.10f)
    fun playLevelUp() = playChord(floatArrayOf(523f, 659f, 784f), 0.25f)
    fun playBossAppear() = playChord(floatArrayOf(110f, 146f, 174f), 0.5f)

    private fun buildTrack(frames: Int): AudioTrack = AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .setAudioFormat(
            AudioFormat.Builder()
                .setSampleRate(sampleRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
        )
        .setBufferSizeInBytes(frames * 2)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

    private fun playTone(freq: Float, vol: Float, dur: Float) {
        Thread {
            try {
                val frames = (sampleRate * dur).toInt()
                val buf = ShortArray(frames) { i ->
                    val t = i.toFloat() / sampleRate
                    val env = 1f - t / dur
                    (sin(TAU * freq * t) * env * vol * Short.MAX_VALUE).toInt().toShort()
                }
                val at = buildTrack(frames)
                at.write(buf, 0, frames)
                at.play()
                Thread.sleep((dur * 1000 + 200).toLong())
                at.release()
            } catch (_: Exception) {}
        }.start()
    }

    private fun playNoise(vol: Float, dur: Float) {
        Thread {
            try {
                val frames = (sampleRate * dur).toInt()
                val buf = ShortArray(frames) { i ->
                    val env = 1f - i.toFloat() / frames
                    ((Math.random().toFloat() * 2 - 1) * env * vol * Short.MAX_VALUE).toInt().toShort()
                }
                val at = buildTrack(frames)
                at.write(buf, 0, frames)
                at.play()
                Thread.sleep((dur * 1000 + 200).toLong())
                at.release()
            } catch (_: Exception) {}
        }.start()
    }

    private fun playChord(freqs: FloatArray, dur: Float) {
        Thread {
            try {
                val frames = (sampleRate * dur).toInt()
                val buf = ShortArray(frames) { i ->
                    val t = i.toFloat() / sampleRate
                    val env = 1f - t / dur
                    var s = 0f
                    for (f in freqs) s += sin(TAU * f * t)
                    (s / freqs.size * env * 0.15f * Short.MAX_VALUE).toInt().toShort()
                }
                val at = buildTrack(frames)
                at.write(buf, 0, frames)
                at.play()
                Thread.sleep((dur * 1000 + 200).toLong())
                at.release()
            } catch (_: Exception) {}
        }.start()
    }
}
