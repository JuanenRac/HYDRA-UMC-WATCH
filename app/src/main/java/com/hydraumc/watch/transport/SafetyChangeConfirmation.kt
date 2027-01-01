// =============================================================================
// HYDRA-UMC-WATCH - app/src/main/java/com/hydraumc/watch/transport/SafetyChangeConfirmation.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0-or-later - see LICENSE
// =============================================================================
package com.hydraumc.watch.transport

import com.hydraumc.watch.protocol.SAFETY_PRESETS
import com.hydraumc.watch.protocol.SyncMessage

/** What a tap on a safety limit did. */
sealed class SafetyTapResult {
    /** The phone companion has not been heard from, so nothing is sent. */
    object CompanionMissing : SafetyTapResult()

    /** First tap taken: a second one on the same limit inside the window sends the change. [windowMs] is how long it has. */
    data class FirstTap(val field: String, val windowMs: Long) : SafetyTapResult()

    /** A second tap that came too soon after the first: ignored, the first still stands. */
    object TooFast : SafetyTapResult()

    /** The second tap: the change is released once; the caller sends it. */
    data class Confirmed(val change: SyncMessage.SafetyLimitsChange) : SafetyTapResult()
}

/**
 * The two deliberate taps that change one of the four safety limits from the wrist. The first tap on a limit arms it, a second tap on the same limit (not
 * sooner than [minGapMs], not later than [secondTapWindowMs]) releases the change exactly once; a tap on another limit starts again. Nothing is kept: the
 * armed limit lives only in this object. The phone applies the change only when it does not lower a protection, so the watch can tighten the server but never
 * loosen it. Pure Kotlin, the caller supplies the clock.
 */
class SafetyChangeConfirmation(
    private val secondTapWindowMs: Long = 6_000L,
    private val minGapMs: Long = 500L,
    private val newRequestId: (Long) -> String = { "watch-safety-$it" },
) {
    private var armedField: String? = null
    private var armedValue: String? = null
    private var firstTapAtMs = 0L

    /** The value the next tap on [field] sets: a flag flips, and the highest preset moves one step down (the safer one), down to the slowest. */
    fun nextValue(field: String, current: SyncMessage.SafetyLimitsStatus): String = when (field) {
        "armRequired" -> (!current.armRequired).toString()
        "requireControllerId" -> (!current.requireControllerId).toString()
        "motionEnabled" -> (!current.motionEnabled).toString()
        else -> SAFETY_PRESETS[(SAFETY_PRESETS.indexOf(current.motionMaxPreset) - 1).coerceAtLeast(0)]
    }

    /** The limit that waits for its second tap, or null. */
    fun armed(nowMs: Long): String? = armedField?.takeIf { nowMs - firstTapAtMs < secondTapWindowMs }

    fun tap(field: String, current: SyncMessage.SafetyLimitsStatus, nowMs: Long, companionAvailable: Boolean): SafetyTapResult {
        if (!companionAvailable) return SafetyTapResult.CompanionMissing
        val value = nextValue(field, current)
        val sameArmed = armedField == field && armedValue == value && nowMs - firstTapAtMs < secondTapWindowMs
        if (!sameArmed) {
            armedField = field
            armedValue = value
            firstTapAtMs = nowMs
            return SafetyTapResult.FirstTap(field, secondTapWindowMs)
        }
        if (nowMs - firstTapAtMs < minGapMs) return SafetyTapResult.TooFast
        val change = SyncMessage.SafetyLimitsChange(protocolVersion = 1, requestId = newRequestId(nowMs), field = field, value = value)
        clear()
        return SafetyTapResult.Confirmed(change)
    }

    fun clear() {
        armedField = null
        armedValue = null
        firstTapAtMs = 0L
    }
}
