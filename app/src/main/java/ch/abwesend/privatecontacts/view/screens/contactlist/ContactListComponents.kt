/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.contactlist

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.model.contact.ContactId
import ch.abwesend.privatecontacts.domain.model.contact.IContactBase
import ch.abwesend.privatecontacts.view.components.ContactAvatar
import ch.abwesend.privatecontacts.view.theme.selectedElement
import ch.abwesend.privatecontacts.view.util.color
import com.wenes.tema.relevoCartao

@ExperimentalFoundationApi
@Composable
fun ContactList(
    contacts: List<IContactBase>,
    selectedContacts: Set<ContactId>,
    scrollingState: LazyListState,
    showTypeIcons: Boolean,
    onContactClicked: (IContactBase) -> Unit,
    onContactLongClicked: (IContactBase) -> Unit,
    /** chamado quando chega uma lista nova; true faz a lista voltar ao topo (depois de mudar o filtro) */
    consumeScrollToTop: () -> Boolean = { false },
) {
    if (contacts.isEmpty()) NoResults()
    else ListOfContacts(
        contacts = contacts,
        selectedContacts = selectedContacts,
        scrollingState = scrollingState,
        consumeScrollToTop = consumeScrollToTop,
        showTypeIcons = showTypeIcons,
        onContactClicked = onContactClicked,
        onContactLongClicked = onContactLongClicked,
    )
}

@Composable
private fun NoResults() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Icon(
            painter = painterResource(id = R.drawable.app_icon_monochrome),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            // a arte ocupa só a metade do meio do desenho
            modifier = Modifier.size(128.dp),
        )
        Text(
            text = stringResource(id = R.string.no_contacts_found),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@ExperimentalFoundationApi
@Composable
private fun ListOfContacts(
    contacts: List<IContactBase>,
    selectedContacts: Set<ContactId>,
    scrollingState: LazyListState,
    consumeScrollToTop: () -> Boolean,
    showTypeIcons: Boolean,
    onContactClicked: (IContactBase) -> Unit,
    onContactLongClicked: (IContactBase) -> Unit,
) {
    val rows = remember(contacts) { contacts.toRows() }
    LaunchedEffect(rows) {
        if (consumeScrollToTop()) scrollingState.scrollToItem(0)
    }

    val navigationBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = scrollingState,
            // space for the action-button or the selection-bar
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp + navigationBarHeight),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = rows,
                key = { row -> row.key },
                contentType = { row -> row.subtitle == null },
                itemContent = { row ->
                    Column(modifier = Modifier.animateItem()) {
                        row.subtitle?.let { Subtitle(text = it) }
                        Contact(
                            row = row,
                            selected = selectedContacts.contains(row.contact.id),
                            showTypeIcon = showTypeIcons,
                            onClicked = onContactClicked,
                            onLongClicked = onContactLongClicked,
                        )
                    }
                }
            )
            item(key = "contactCount") { ContactCount(count = contacts.size) }
        }
        FastScroller(letters = rows.map { it.letter }, scrollingState = scrollingState)
    }
}

private data class ContactRow(
    val key: String,
    val contact: IContactBase,
    val letter: String,
    /** only set for the first contact of a letter-group */
    val subtitle: String?,
    val isLastOfGroup: Boolean,
)

private fun List<IContactBase>.toRows(): List<ContactRow> {
    val letters = map { it.displayName.firstOrNull()?.uppercase().orEmpty() }
    val occurrences = mutableMapOf<String, Int>()

    return mapIndexed { index, contact ->
        val letter = letters[index]
        val id = contact.id.toString()
        val occurrence = occurrences.getOrDefault(id, 0)
        occurrences[id] = occurrence + 1

        ContactRow(
            key = "$id#$occurrence",
            contact = contact,
            letter = letter,
            subtitle = letter.takeIf { letter != letters.getOrNull(index - 1) },
            isLastOfGroup = letter != letters.getOrNull(index + 1),
        )
    }
}

@Composable
private fun Subtitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 8.dp),
    )
}

/** Consecutive rows with the same first letter look like one single card */
@ExperimentalFoundationApi
@Composable
private fun Contact(
    row: ContactRow,
    selected: Boolean,
    showTypeIcon: Boolean,
    onClicked: (IContactBase) -> Unit,
    onLongClicked: (IContactBase) -> Unit,
) {
    val contact = row.contact
    val isFirst = row.subtitle != null
    val topCorner = if (isFirst) 16.dp else 0.dp
    val bottomCorner = if (row.isLastOfGroup) 16.dp else 0.dp
    val shape = RoundedCornerShape(
        topStart = topCorner,
        topEnd = topCorner,
        bottomStart = bottomCorner,
        bottomEnd = bottomCorner,
    )
    val background by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.selectedElement
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = tween(durationMillis = 320),
        label = "contactBackground",
    )

    Surface(
        shape = shape,
        color = background,
        modifier = Modifier
            .fillMaxWidth()
            .clipShadowBetweenRows(isFirst = isFirst, isLast = row.isLastOfGroup)
            .relevoCartao(shape, topo = isFirst, base = row.isLastOfGroup),
    ) {
        Column(
            modifier = Modifier.combinedClickable(
                onClick = { onClicked(contact) },
                onLongClick = { onLongClicked(contact) }
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                ContactAvatar(contact = contact, selected = selected)
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = contact.displayName,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (showTypeIcon) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = contact.type.icon,
                        contentDescription = stringResource(id = contact.type.label),
                        tint = contact.type.color,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (!row.isLastOfGroup) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

private fun Modifier.clipShadowBetweenRows(isFirst: Boolean, isLast: Boolean): Modifier = drawWithContent {
    val shadowSpace = 8.dp.toPx()
    clipRect(
        left = -shadowSpace,
        top = if (isFirst) -shadowSpace else 0f,
        right = size.width + shadowSpace,
        bottom = if (isLast) size.height + shadowSpace else size.height,
    ) {
        this@drawWithContent.drawContent()
    }
}

/** quantidade de contatos da lista, no fim dela (fica depois das letras, sem mudar a rolagem rápida) */
@Composable
private fun ContactCount(count: Int) {
    Text(
        text = pluralStringResource(id = R.plurals.contact_count, count = count, count),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
    )
}
