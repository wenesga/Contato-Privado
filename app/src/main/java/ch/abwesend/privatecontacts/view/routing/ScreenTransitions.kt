/*
 * Animações de troca de tela.
 * Toda tela empilhada desliza da direita por cima, e a de baixo recua um pouco.
 */

package ch.abwesend.privatecontacts.view.routing

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry

private const val DURATION_MILLIS = 320
private typealias TransitionScope = AnimatedContentTransitionScope<NavBackStackEntry>

private fun <T> motion() = tween<T>(DURATION_MILLIS, easing = FastOutSlowInEasing)

fun TransitionScope.screenEnter(): EnterTransition =
    slideInHorizontally(motion()) { fullWidth -> fullWidth }

fun TransitionScope.screenExit(): ExitTransition =
    slideOutHorizontally(motion()) { fullWidth -> -fullWidth / 5 }

// a volta acompanha o dedo no gesto de voltar: com curva, a tela ficava parada no começo e depois pulava
private fun <T> popMotion() = tween<T>(DURATION_MILLIS, easing = LinearEasing)

fun TransitionScope.screenPopEnter(): EnterTransition =
    slideInHorizontally(popMotion()) { fullWidth -> -fullWidth / 5 }

fun TransitionScope.screenPopExit(): ExitTransition =
    slideOutHorizontally(popMotion()) { fullWidth -> fullWidth }
