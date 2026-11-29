package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.compositionLocalOf
import com.example.R

enum class SoundCue {
    TAP,
    MENU_OPEN,
    MENU_CLOSE,
    FAVORITE,
    SAVE,
    DELETE
}

class SoundEffectManager(context: Context) {
    private val appContext = context.applicationContext
    @Volatile
    var enabled: Boolean = true

    private val loadedIds = mutableSetOf<Int>()
    private val soundIds = mutableMapOf<SoundCue, Int>()

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            }
        }
        runCatching {
            soundIds[SoundCue.TAP] = soundPool.load(appContext, R.raw.sfx_tap, 1)
            soundIds[SoundCue.MENU_OPEN] = soundPool.load(appContext, R.raw.sfx_menu_open, 1)
            soundIds[SoundCue.MENU_CLOSE] = soundPool.load(appContext, R.raw.sfx_menu_close, 1)
            soundIds[SoundCue.FAVORITE] = soundPool.load(appContext, R.raw.sfx_favorite, 1)
            soundIds[SoundCue.SAVE] = soundPool.load(appContext, R.raw.sfx_save, 1)
            soundIds[SoundCue.DELETE] = soundPool.load(appContext, R.raw.sfx_delete, 1)
        }
    }

    fun play(cue: SoundCue) {
        if (!enabled) return
        val id = soundIds[cue] ?: return
        if (!loadedIds.contains(id)) return
        val volume = when (cue) {
            SoundCue.TAP -> 0.35f
            SoundCue.MENU_OPEN, SoundCue.MENU_CLOSE -> 0.42f
            SoundCue.FAVORITE -> 0.48f
            SoundCue.SAVE -> 0.50f
            SoundCue.DELETE -> 0.40f
        }
        runCatching {
            soundPool.play(id, volume, volume, 1, 0, 1.0f)
        }
    }

    fun release() {
        runCatching {
            soundPool.release()
        }
    }
}

val LocalSoundManager = compositionLocalOf<SoundEffectManager?> { null }
