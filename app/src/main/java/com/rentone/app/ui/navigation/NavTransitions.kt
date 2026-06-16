package com.rentone.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

private const val DURATION_MS = 280

fun AnimatedContentTransitionScope<*>.slideInFromEnd(): EnterTransition =
    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(DURATION_MS)) +
        fadeIn(tween(DURATION_MS))

fun AnimatedContentTransitionScope<*>.slideOutToStart(): ExitTransition =
    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(DURATION_MS)) +
        fadeOut(tween(DURATION_MS))

fun AnimatedContentTransitionScope<*>.slideInFromStart(): EnterTransition =
    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(DURATION_MS)) +
        fadeIn(tween(DURATION_MS))

fun AnimatedContentTransitionScope<*>.slideOutToEnd(): ExitTransition =
    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(DURATION_MS)) +
        fadeOut(tween(DURATION_MS))
