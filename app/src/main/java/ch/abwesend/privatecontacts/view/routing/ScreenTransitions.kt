/*
 * Animações de troca de tela.
 * Entre abas: "fade through" (a tela que sai some rápido, a que entra cresce de 92%), sem as duas sobrepostas.
 * Tela empilhada (contato, editar, Introdução, Sobre): desliza da direita por cima, e a de baixo recua um pouco.
 */

package ch.abwesend.privatecontacts.view.routing

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry

private const val DURATION_MILLIS = 320
private const val TAB_EXIT_MILLIS = 90

private typealias TransitionScope = AnimatedContentTransitionScope<NavBackStackEntry>

private val tabKeys = Screen.tabScreens.map { it.key }.toSet()

private fun TransitionScope.isTabChange(): Boolean =
    initialState.destination.route in tabKeys && targetState.destination.route in tabKeys

private fun <T> motion() = tween<T>(DURATION_MILLIS, easing = FastOutSlowInEasing)

private fun tabEnter(): EnterTransition =
    fadeIn(tween(DURATION_MILLIS - TAB_EXIT_MILLIS, delayMillis = TAB_EXIT_MILLIS)) +
        scaleIn(tween(DURATION_MILLIS - TAB_EXIT_MILLIS, delayMillis = TAB_EXIT_MILLIS), initialScale = 0.92f)

private fun tabExit(): ExitTransition = fadeOut(tween(TAB_EXIT_MILLIS))

fun TransitionScope.screenEnter(): EnterTransition =
    if (isTabChange()) tabEnter() else slideInHorizontally(motion()) { fullWidth -> fullWidth }

fun TransitionScope.screenExit(): ExitTransition =
    if (isTabChange()) tabExit() else slideOutHorizontally(motion()) { fullWidth -> -fullWidth / 5 }

fun TransitionScope.screenPopEnter(): EnterTransition =
    if (isTabChange()) tabEnter() else slideInHorizontally(motion()) { fullWidth -> -fullWidth / 5 }

fun TransitionScope.screenPopExit(): ExitTransition =
    if (isTabChange()) tabExit() else slideOutHorizontally(motion()) { fullWidth -> fullWidth }
