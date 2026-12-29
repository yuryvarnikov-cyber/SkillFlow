package com.example.skillflow.ui.components

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Each signal has its own rhythm, so it can be recognised without looking at the screen. */
enum class TrainingSignal(val beepsMs: List<Long>) {
    /** One long beep: start working. */
    START(listOf(500L)),

    /** Two beeps: change side or direction. */
    SWITCH(listOf(180L, 180L)),

    /** Three short beeps: the exercise or the rest is over. */
    FINISH(listOf(120L, 120L, 120L))
}

/** Sound uses the media volume. A phone without sound or vibration must never break a workout. */
class TrainingSignals(context: Context, private val scope: CoroutineScope) {
    private val tone = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }.getOrNull()

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        context.getSystemService(Vibrator::class.java)
    }

    fun play(signal: TrainingSignal) {
        // Pause, beep, pause, beep...
        val pattern = signal.beepsMs.flatMap { listOf(PAUSE_MS, it) }.toLongArray().also { it[0] = 0L }
        runCatching { vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1)) }
        scope.launch {
            signal.beepsMs.forEach { ms ->
                runCatching { tone?.startTone(ToneGenerator.TONE_DTMF_9, ms.toInt()) }
                delay(ms + PAUSE_MS)
            }
        }
    }

    fun release() {
        runCatching { tone?.release() }
    }

    private companion object {
        const val PAUSE_MS = 120L
    }
}

@Composable
fun rememberTrainingSignals(): TrainingSignals {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val signals = remember { TrainingSignals(context.applicationContext, scope) }
    DisposableEffect(signals) { onDispose { signals.release() } }
    return signals
}
