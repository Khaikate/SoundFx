package com.lumisnow.soundfx

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer

/** Gắn các hiệu ứng âm thanh (Volume Boost, Bass Boost, Equalizer) vào audio session. Máy không hỗ trợ tự bỏ qua. */
class FxChain(session: Int) {
    private val loud = runCatching { LoudnessEnhancer(session) }.getOrNull()
    private val bass = runCatching { BassBoost(0, session) }.getOrNull()
    private val eq = runCatching { Equalizer(0, session) }.getOrNull()

    fun apply(s: FxState) {
        loud?.let {
            runCatching {
                it.setTargetGain((s.boost * 2000).toInt()) // mB: 2000 = +20 dB
                it.setEnabled(s.on && s.boost > 0f)
            }
        }

        bass?.let {
            runCatching {
                it.setStrength((s.bassBoost * 1000).toInt().toShort()) // 0..1000
                it.setEnabled(s.on && s.bassBoost > 0f)
            }
        }

        eq?.let {
            runCatching {
                if (!s.on) {
                    it.setEnabled(false)
                    return@let
                }
                val numBands = it.numberOfBands.toInt()
                val range = it.bandLevelRange
                if (numBands > 0 && range != null && range.size >= 2) {
                    val gains = s.preset.gains
                    val minMB = range[0].toInt()
                    val maxMB = range[1].toInt()
                    for (i in 0 until numBands) {
                        val gainIdx = (i * gains.size) / numBands
                        val norm = gains[gainIdx.coerceIn(0, gains.size - 1)]
                        val targetMB = if (norm >= 0f) {
                            (norm * maxMB).toInt().toShort()
                        } else {
                            (-norm * minMB).toInt().toShort()
                        }
                        it.setBandLevel(i.toShort(), targetMB)
                    }
                    it.setEnabled(s.preset != FxPreset.NORMAL)
                }
            }
        }
    }

    fun release() {
        runCatching { loud?.release() }
        runCatching { bass?.release() }
        runCatching { eq?.release() }
    }
}
