package cn.heartbath.mambo_lear_hub.manbolearhub.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.PathEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.graphics.Path
import androidx.navigation.NavBackStackEntry

private const val NAV_DURATION = 450

// 对应 Android 36 Activity 转场的 fast_out_extra_slow_in 曲线。
private val ActivityEasing = PathEasing(Path().apply {
    moveTo(0f, 0f)
    cubicTo(0.05f, 0f, 0.133333f, 0.06f, 0.166666f, 0.4f)
    cubicTo(0.208333f, 0.82f, 0.25f, 1f, 1f, 1f)
})

internal class AppNavTransitions(private val offsetPx: Int) {

    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        slideInHorizontally(
            animationSpec = tween(durationMillis = NAV_DURATION, easing = ActivityEasing),
            initialOffsetX = { offsetPx }
        ) + fadeIn(
            animationSpec = tween(durationMillis = 83, delayMillis = 50, easing = LinearEasing)
        )
    }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        slideOutHorizontally(
            animationSpec = tween(durationMillis = NAV_DURATION, easing = ActivityEasing),
            targetOffsetX = { -offsetPx }
        )
    }

    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        slideInHorizontally(
            animationSpec = tween(durationMillis = NAV_DURATION, easing = ActivityEasing),
            initialOffsetX = { -offsetPx }
        )
    }

    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        slideOutHorizontally(
            animationSpec = tween(durationMillis = NAV_DURATION, easing = ActivityEasing),
            targetOffsetX = { offsetPx }
        ) + fadeOut(
            animationSpec = tween(durationMillis = 83, delayMillis = 35, easing = LinearEasing)
        )
    }
}
