package com.lumisnow.soundfx

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

enum class FxPreset(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val defaultBass: Float, // 0..1
    val gains: FloatArray, // 5 dải tần: 60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz (-1f..1f)
) {
    NORMAL("Bình thường", "Âm thanh gốc", "🎵", 0f, floatArrayOf(0f, 0f, 0f, 0f, 0f)),
    ROCK("Rock", "Bass lực & Treble sắc", "🎸", 0.5f, floatArrayOf(0.6f, 0.3f, -0.1f, 0.4f, 0.7f)),
    POP("Pop", "Tăng vocal & Lời hát", "🎤", 0.3f, floatArrayOf(-0.1f, 0.2f, 0.5f, 0.3f, 0.1f)),
    BASS_BOOST("Siêu Trầm", "Bass đập cực mạnh EDM", "🔊", 0.85f, floatArrayOf(0.9f, 0.7f, 0.1f, -0.2f, -0.3f)),
    ACOUSTIC("Truyền cảm", "Trong trẻo mượt mà", "🎻", 0.2f, floatArrayOf(0.2f, 0.3f, 0.4f, 0.5f, 0.4f)),
    JAZZ("Jazz & Soft", "Ấm áp và dịu êm", "🎷", 0.35f, floatArrayOf(0.4f, 0.2f, -0.1f, 0.2f, 0.3f)),
    GAMING("Game & Phim", "Âm thanh vòm sống động", "🎧", 0.6f, floatArrayOf(0.7f, 0.1f, 0.3f, 0.6f, 0.8f));
}

data class FxState(
    val on: Boolean = false,
    val boost: Float = 0f,     // 0..1  ↔  0..+20 dB
    val bassBoost: Float = 0f, // 0..1  ↔  0..100% Bass
    val preset: FxPreset = FxPreset.NORMAL,
)

/** Trạng thái dùng chung giữa UI và service (cùng process), tự lưu vào SharedPreferences. */
object FxStore {
    val state = MutableStateFlow(FxState())
    private var sp: SharedPreferences? = null

    fun init(c: Context) {
        if (sp != null) return
        val p = c.applicationContext.getSharedPreferences("fx", Context.MODE_PRIVATE).also { sp = it }
        val presetName = p.getString("preset", FxPreset.NORMAL.name) ?: FxPreset.NORMAL.name
        val preset = runCatching { FxPreset.valueOf(presetName) }.getOrDefault(FxPreset.NORMAL)
        state.value = FxState(
            on = p.getBoolean("on", false),
            boost = p.getFloat("boost", 0f),
            bassBoost = p.getFloat("bassBoost", 0f),
            preset = preset,
        )
    }

    fun set(f: (FxState) -> FxState) {
        state.update(f)
        val (on, boost, bassBoost, preset) = state.value
        sp?.edit {
            putBoolean("on", on)
            putFloat("boost", boost)
            putFloat("bassBoost", bassBoost)
            putString("preset", preset.name)
        }
    }
}
