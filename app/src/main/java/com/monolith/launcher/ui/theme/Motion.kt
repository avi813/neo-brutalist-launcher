package com.monolith.launcher.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import com.monolith.launcher.data.model.AnimationLevel

/**
 * Mechanical, crisp, deliberate motion tokens for Monolith.
 * Respects both user AnimationLevel and Android system animator scale.
 */
@Immutable
data class MonolithMotion(
    val effectiveLevel: AnimationLevel
) {
    val isEnabled: Boolean get() = effectiveLevel != AnimationLevel.OFF
    val isFull: Boolean get() = effectiveLevel == AnimationLevel.FULL

    val microMs: Int
        get() = when (effectiveLevel) {
            AnimationLevel.FULL -> 110
            AnimationLevel.REDUCED -> 60
            AnimationLevel.OFF -> 0
        }

    val digitRollMs: Int
        get() = when (effectiveLevel) {
            AnimationLevel.FULL -> 190
            AnimationLevel.REDUCED -> 90
            AnimationLevel.OFF -> 0
        }

    val transitionMs: Int
        get() = when (effectiveLevel) {
            AnimationLevel.FULL -> 260
            AnimationLevel.REDUCED -> 120
            AnimationLevel.OFF -> 0
        }

    val staggerMs: Int
        get() = when (effectiveLevel) {
            AnimationLevel.FULL -> 22
            AnimationLevel.REDUCED -> 0
            AnimationLevel.OFF -> 0
        }

    fun <T> microTween(): FiniteAnimationSpec<T> =
        if (!isEnabled) snap() else tween(durationMillis = microMs, easing = CrispEaseOut)

    fun <T> transitionTween(): FiniteAnimationSpec<T> =
        if (!isEnabled) snap() else tween(durationMillis = transitionMs, easing = CrispEaseOut)

    fun <T> mechanicalSpring(): FiniteAnimationSpec<T> =
        if (!isEnabled) {
            snap()
        } else {
            spring(
                dampingRatio = 0.92f,
                stiffness = if (isFull) Spring.StiffnessHigh else Spring.StiffnessHigh * 1.5f
            )
        }

    companion object {
        val CrispEaseOut = CubicBezierEasing(0.18f, 0f, 0f, 1f)

        fun resolve(userLevel: AnimationLevel, systemScale: Float): MonolithMotion {
            if (systemScale <= 0.01f) return MonolithMotion(AnimationLevel.OFF)
            if (systemScale < 0.6f && userLevel == AnimationLevel.FULL) {
                return MonolithMotion(AnimationLevel.REDUCED)
            }
            return MonolithMotion(userLevel)
        }
    }
}
