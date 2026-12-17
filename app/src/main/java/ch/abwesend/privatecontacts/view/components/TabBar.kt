/*
 * Barra de abas solta embaixo (Contatos, Grupos, Backup e Configurações), no lugar do menu lateral.
 * A peça da aba escolhida desliza até a aba tocada. Só ícone: "Configurações" não caberia como rótulo.
 */

package ch.abwesend.privatecontacts.view.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.view.routing.Screen

private val OUTER_GAP = 14.dp
private val BOTTOM_GAP = 4.dp
private val BAR_HEIGHT = 64.dp
private val INNER_GAP = 6.dp
private const val SLIDE_MILLIS = 320

@Composable
fun AppTabBar(selectedScreen: Screen, onTabSelected: (Screen) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f
    val tabs = Screen.tabScreens
    val selectedIndex = tabs.indexOf(selectedScreen).coerceAtLeast(0)
    val pillPosition by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = tween(SLIDE_MILLIS, easing = FastOutSlowInEasing),
        label = "tabPill",
    )
    val barShape = RoundedCornerShape(BAR_HEIGHT / 2)
    val pillShape = RoundedCornerShape(BAR_HEIGHT / 2 - INNER_GAP)
    val barColor = if (isDark) lerp(colors.surfaceContainerLowest, colors.surfaceContainerLow, 0.35f)
    else colors.surfaceContainerLowest
    val navigationBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Surface(
        shape = barShape,
        color = barColor,
        shadowElevation = if (isDark) 0.dp else 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            // a barra entra até a metade da área da barra de gestos
            .padding(bottom = navigationBarHeight / 2 + BOTTOM_GAP)
            .padding(start = OUTER_GAP, end = OUTER_GAP, top = OUTER_GAP)
            .height(BAR_HEIGHT),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(INNER_GAP)) {
            val tabWidth = maxWidth / tabs.size
            Box(
                modifier = Modifier
                    .offset(x = tabWidth * pillPosition)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .clip(pillShape)
                    .background(colors.surfaceContainerHigh)
            )
            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEachIndexed { index, screen ->
                    val isSelected = index == selectedIndex
                    val name = stringResource(id = screen.titleRes)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(pillShape)
                            .clickable(role = Role.Tab) { if (!isSelected) onTabSelected(screen) }
                            .semantics {
                                contentDescription = name
                                selected = isSelected
                            },
                    ) {
                        Icon(
                            imageVector = tabIcon(screen, isSelected),
                            contentDescription = null,
                            tint = if (isSelected) colors.primary else colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/** preenchido na aba escolhida, vazado nas outras */
private fun tabIcon(screen: Screen, isSelected: Boolean): ImageVector = when (screen) {
    Screen.ContactList -> if (isSelected) Icons.Filled.Contacts else Icons.Outlined.Contacts
    Screen.ContactGroups -> if (isSelected) Icons.Filled.Groups else Icons.Outlined.Groups
    Screen.ImportExport -> if (isSelected) Icons.Filled.Backup else Icons.Outlined.Backup
    Screen.Settings -> if (isSelected) Icons.Filled.Settings else Icons.Outlined.Settings
    else -> screen.icon
}
