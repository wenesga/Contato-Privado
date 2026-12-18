/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.contactlist

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.model.appearance.SecondTabMode
import ch.abwesend.privatecontacts.domain.settings.ISettingsState

enum class ContactListTab(
    val index: Int, // ascending
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    val showContactTypeIcons: Boolean,
    val requiresPermission: Boolean,
    val isVisible: (ISettingsState) -> Boolean,
) {
    SECRET_CONTACTS(
        index = 0,
        label = R.string.secret_contacts_tab_title,
        icon = R.drawable.ic_tab_secret,
        showContactTypeIcons = false,
        requiresPermission = false,
        isVisible = { true }
    ),
    PUBLIC_CONTACTS(
        index = 1,
        label = R.string.public_contacts_tab_title,
        icon = R.drawable.ic_tab_public,
        showContactTypeIcons = true,
        requiresPermission = true,
        isVisible = { settings -> settings.secondTabMode == SecondTabMode.PUBLIC_CONTACTS }
    ),
    ALL_CONTACTS(
        index = 1, // same index as public-contacts because always only one of them is visible
        label = R.string.all_contacts_tab_title,
        icon = R.drawable.ic_tab_public,
        showContactTypeIcons = true,
        requiresPermission = true,
        isVisible = { settings -> settings.secondTabMode == SecondTabMode.ALL_CONTACTS }
    ),
    ;

    companion object {
        val valuesSorted: List<ContactListTab> by lazy { entries.toList().sortedBy { it.index } }
        val default: ContactListTab by lazy { valuesSorted.first() }
    }
}

/** as listas que viram abas no topo: sem os contatos do celular, só a dos secretos */
fun visibleContactListTabs(settings: ISettingsState): List<ContactListTab> =
    if (settings.showAndroidContacts) {
        ContactListTab.valuesSorted.filter { it.isVisible(settings) }
    } else listOf(ContactListTab.default)
