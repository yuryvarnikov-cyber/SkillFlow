package com.example.skillflow.ui.components

import android.os.SystemClock

/** Monotonic clock: unlike the wall clock it never jumps when the phone time is changed. */
fun nowMs(): Long = SystemClock.elapsedRealtime()

/** Whole seconds left until [endsAt], rounded up, so that a countdown shows 3, 2, 1. */
fun secondsUntil(endsAt: Long): Int = ((endsAt - nowMs()).coerceAtLeast(0L) + 999L).div(1000L).toInt()
