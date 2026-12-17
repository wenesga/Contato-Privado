/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.view.components.AppTabBar
import ch.abwesend.privatecontacts.view.components.buttons.MenuBackButton
import ch.abwesend.privatecontacts.view.theme.appTopAppBarColors
import ch.abwesend.privatecontacts.view.model.screencontext.IScreenContextBase
import ch.abwesend.privatecontacts.view.model.screencontext.isGenericNavigationAllowed
import ch.abwesend.privatecontacts.view.routing.Screen
import ch.abwesend.privatecontacts.view.util.setMainContentSafeAreaPadding
import kotlin.contracts.ExperimentalContracts

private val hidden: @Composable () -> Unit = {}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalContracts::class, ExperimentalLayoutApi::class)
@Composable
fun BaseScreen(
    screenContext: IScreenContextBase,
    selectedScreen: Screen,
    invertTopAndBottomBars: Boolean = screenContext.settings.invertTopAndBottomBars,
    topBarActions: @Composable RowScope.() -> Unit = {},
    /** troca a ação da seta de voltar da barra (por padrão sai da tela) */
    onBackClick: (() -> Unit)? = null,
    topBar: @Composable () -> Unit = {
        BaseTopBar(
            screenContext = screenContext,
            selectedScreen = selectedScreen,
            actions = topBarActions,
            onBackClick = onBackClick,
        )
    },
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    // a barra de abas some com o teclado aberto, para não subir junto com ele
    val showTabBar = selectedScreen.isTab && isGenericNavigationAllowed(screenContext) && !WindowInsets.isImeVisible
    val tabBar: @Composable () -> Unit = {
        if (showTabBar && isGenericNavigationAllowed(screenContext)) {
            AppTabBar(selectedScreen = selectedScreen, onTabSelected = { screenContext.navigateToTab(it) })
        }
    }

    Scaffold(
        topBar = if (invertTopAndBottomBars) hidden else topBar,
        bottomBar = when {
            invertTopAndBottomBars -> {
                {
                    Column {
                        topBar()
                        if (showTabBar) {
                            tabBar()
                        } else {
                            val navBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                            val imeHeight = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height((navBarHeight - imeHeight).coerceAtLeast(0.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                            )
                        }
                    }
                }
            }
            showTabBar -> tabBar
            else -> hidden
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier
            .setMainContentSafeAreaPadding(
                invertTopAndBottomBars = invertTopAndBottomBars,
                addHorizontalPadding = false,
                // a barra de abas já cuida da barra de gestos
                bottomBarHandlesInsets = invertTopAndBottomBars || showTabBar,
            )
            // when the bar sits at the bottom, consume the status-bar inset so the bottom-placed
            // TopAppBar does not add its default top inset as spurious padding
            .then(
                if (invertTopAndBottomBars) Modifier.consumeWindowInsets(WindowInsets.statusBars)
                else Modifier
            ),
        floatingActionButton = floatingActionButton,
        content = { padding -> content(padding) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BaseTopBar(
    screenContext: IScreenContextBase,
    selectedScreen: Screen,
    actions: @Composable RowScope.() -> Unit = {},
    onBackClick: (() -> Unit)? = null,
) {
    TopAppBar(
        title = { Text(text = stringResource(id = selectedScreen.titleRes)) },
        navigationIcon = {
            // nas abas não há seta de voltar, a não ser quando a tela abre uma página dentro dela
            if (!selectedScreen.isTab || onBackClick != null) {
                MenuBackButton(onBackButtonClicked = { onBackClick?.invoke() ?: screenContext.navigateUp() })
            }
        },
        actions = actions,
        colors = appTopAppBarColors(),
    )
}
