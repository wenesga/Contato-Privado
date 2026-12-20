/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.contactlist

import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Row
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.flow.InactiveResource
import ch.abwesend.privatecontacts.domain.model.contact.IContactBase
import ch.abwesend.privatecontacts.view.components.CancelIcon
import ch.abwesend.privatecontacts.view.components.SearchIcon
import ch.abwesend.privatecontacts.view.components.buttons.BackIconButton
import ch.abwesend.privatecontacts.view.components.buttons.FilterIconButton
import ch.abwesend.privatecontacts.view.components.buttons.SearchIconButton
import ch.abwesend.privatecontacts.view.model.ContactListScreenState.BulkMode
import ch.abwesend.privatecontacts.view.model.ContactListScreenState.Normal
import ch.abwesend.privatecontacts.view.model.ContactListScreenState.Search
import ch.abwesend.privatecontacts.view.theme.appTopAppBarColors
import ch.abwesend.privatecontacts.view.util.createKeyboardAndFocusManager
import kotlinx.coroutines.FlowPreview

private const val TRANSITION_MILLIS = 250

@FlowPreview
@Composable
fun ContactListTopBar(
    viewModel: ContactListViewModel,
    openSettings: () -> Unit,
) {
    AnimatedContent(
        targetState = viewModel.screenState.value,
        // só a troca de barra anima: digitar ou marcar contatos continua na mesma
        contentKey = { it::class },
        transitionSpec = {
            val enter = fadeIn(tween(TRANSITION_MILLIS)) + slideInHorizontally(tween(TRANSITION_MILLIS)) { it / 8 }
            enter togetherWith fadeOut(tween(TRANSITION_MILLIS / 2))
        },
        label = "topBar",
    ) { screenState ->
        when (screenState) {
            is Normal -> NormalTopBar(
                viewModel = viewModel,
                showSearch = { viewModel.showSearch() },
                openSettings = openSettings,
            )
            is Search -> SearchTopBar(
                viewModel = viewModel,
                searchText = screenState.searchText,
                changeSearchText = { viewModel.changeSearchQuery(it) },
                resetSearch = { viewModel.reloadContacts(resetSearch = true) }
            )
            is BulkMode -> BulkModeTopBar(
                viewModel = viewModel,
                selectedContacts = screenState.selectedContacts,
                disableBulkMode = { viewModel.setBulkMode(enabled = false) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NormalTopBar(
    viewModel: ContactListViewModel,
    showSearch: () -> Unit,
    openSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        // ícone e nome pequenos, para caberem ao lado dos quatro botões
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        },
        modifier = modifier,
        actions = {
            // botões um pouco mais juntos, para o nome caber inteiro
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 40.dp) {
                // o filtro vem primeiro: ele some em algumas abas e os outros não mudam de lugar
                ContactGroupFilterAction(viewModel = viewModel)
                SyncIndicator(viewModel)
                SearchIconButton { showSearch() }
                IconButton(onClick = openSettings) {
                    Icon(Icons.Default.Settings, contentDescription = stringResource(id = R.string.screen_settings))
                }
            }
        },
        colors = appTopAppBarColors(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchTopBar(
    viewModel: ContactListViewModel,
    searchText: String,
    modifier: Modifier = Modifier,
    changeSearchText: (String) -> Unit,
    resetSearch: () -> Unit
) {
    val backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val contentColor = MaterialTheme.colorScheme.onSurface
    TopAppBar(
        title = { SearchField(searchText, backgroundColor, contentColor) { changeSearchText(it) } },
        navigationIcon = { BackIconButton { resetSearch() } },
        modifier = modifier,
        actions = { ContactGroupFilterAction(viewModel = viewModel) },
        colors = appTopAppBarColors(),
    )
    BackHandler { resetSearch() }
}

@Composable
private fun ContactGroupFilterAction(viewModel: ContactListViewModel) {
    if (viewModel.selectedTab.value != ContactListTab.SECRET_CONTACTS) {
        return
    }

    var dropDownMenuExpanded: Boolean by remember { mutableStateOf(false) }

    FilterIconButton(numberOfActiveFilters = viewModel.contactGroupFilter.value.size) {
        viewModel.loadFilterableContactGroups()
        dropDownMenuExpanded = true
    }
    ContactGroupFilterMenu(
        viewModel = viewModel,
        expanded = dropDownMenuExpanded,
        onCloseMenu = { dropDownMenuExpanded = false },
    )
}

@Composable
private fun ContactGroupFilterMenu(
    viewModel: ContactListViewModel,
    expanded: Boolean,
    onCloseMenu: () -> Unit,
) {
    val contactGroups = viewModel.filterableContactGroups.value
    val selectedGroups = viewModel.contactGroupFilter.value

    DropdownMenu(expanded = expanded, onDismissRequest = onCloseMenu) {
        if (contactGroups.isEmpty()) {
            Text(
                text = stringResource(id = R.string.no_contact_groups_exist),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        DropdownMenuItem(
            text = { Text(text = stringResource(id = R.string.clear_filter)) },
            trailingIcon = { Icons.Default.Close },
            enabled = selectedGroups.isNotEmpty(),
            onClick = {
                viewModel.clearContactGroupFilter()
                onCloseMenu()
            },
        )
        HorizontalDivider()
        contactGroups.forEach { contactGroup ->
            val groupName = contactGroup.id.name
            DropdownMenuItem(
                text = { Text(text = groupName) },
                leadingIcon = {
                    Checkbox(
                        checked = selectedGroups.contains(groupName),
                        onCheckedChange = null,
                    )
                },
                onClick = { viewModel.toggleContactGroupFilter(groupName) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BulkModeTopBar(
    viewModel: ContactListViewModel,
    selectedContacts: Set<IContactBase>,
    modifier: Modifier = Modifier,
    disableBulkMode: () -> Unit
) {
    val allContacts = viewModel.contacts.collectAsStateWithLifecycle(initialValue = InactiveResource()).value
    val allSelected = allContacts.valueOrNull?.size == selectedContacts.size

    TopAppBar(
        title = { Text(text = stringResource(id = R.string.contact_list_bulk_mode_title, selectedContacts.size)) },
        navigationIcon = { BackIconButton { disableBulkMode() } },
        modifier = modifier,
        colors = appTopAppBarColors(),
        actions = {
            IconButton(
                onClick = { if (allSelected) viewModel.deselectAllContacts() else viewModel.selectAllContacts() }
            ) {
                Icon(
                    imageVector = Icons.Default.SelectAll,
                    contentDescription = stringResource(
                        id = if (allSelected) R.string.deselect_all else R.string.select_all
                    ),
                )
            }
        }
    )
    BackHandler { disableBulkMode() }
}

@Composable
private fun SearchField(query: String, backgroundColor: Color, contentColor: Color, onQueryChanged: (String) -> Unit) {
    val focusRequester = remember { FocusRequester() }
    val manager = createKeyboardAndFocusManager()

    TextField(
        value = query,
        onValueChange = onQueryChanged,
        maxLines = 1,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = backgroundColor,
            unfocusedContainerColor = backgroundColor,
            focusedTextColor = contentColor,
            unfocusedTextColor = contentColor,
            focusedPlaceholderColor = contentColor.copy(alpha = 0.7f),
            unfocusedPlaceholderColor = contentColor.copy(alpha = 0.7f),
            focusedLeadingIconColor = contentColor,
            unfocusedLeadingIconColor = contentColor,
            focusedTrailingIconColor = contentColor,
            unfocusedTrailingIconColor = contentColor,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        shape = RoundedCornerShape(12.dp),
        textStyle = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 8.dp)
            .focusRequester(focusRequester),
        placeholder = { Text(text = stringResource(id = R.string.search)) },
        leadingIcon = { SearchIcon() },
        trailingIcon = {
            if (query.isNotEmpty()) {
                CancelIcon(Modifier.clickable { onQueryChanged("") })
            }
        },
        keyboardOptions = KeyboardOptions.Default.copy(
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(onSearch = {
            manager.closeKeyboardAndClearFocus()
        })
    )

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}
