/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ch.abwesend.privatecontacts.view.components.buttons.MenuBackButton
import ch.abwesend.privatecontacts.view.model.screencontext.IScreenContextBase
import ch.abwesend.privatecontacts.view.routing.Screen
import ch.abwesend.privatecontacts.view.theme.appTopAppBarColors
import ch.abwesend.privatecontacts.view.util.setMainContentSafeAreaPadding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaseScreen(
    screenContext: IScreenContextBase,
    selectedScreen: Screen,
    /** true quando o conteúdo tem a própria barra embaixo, que já cuida da barra de gestos */
    bottomBarHandlesInsets: Boolean = false,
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
    Scaffold(
        topBar = topBar,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.setMainContentSafeAreaPadding(
            addHorizontalPadding = false,
            bottomBarHandlesInsets = bottomBarHandlesInsets,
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
            MenuBackButton(onBackButtonClicked = { onBackClick?.invoke() ?: screenContext.navigateUp() })
        },
        actions = actions,
        colors = appTopAppBarColors(),
    )
}
