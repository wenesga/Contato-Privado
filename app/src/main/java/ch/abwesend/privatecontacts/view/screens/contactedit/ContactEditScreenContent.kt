/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.contactedit

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Visibility
import ch.abwesend.privatecontacts.view.components.inputs.AppTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization.Companion.Words
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.flow.InactiveResource
import ch.abwesend.privatecontacts.domain.lib.logging.logger
import ch.abwesend.privatecontacts.domain.model.contact.ContactType
import ch.abwesend.privatecontacts.domain.model.contact.IContactEditable
import ch.abwesend.privatecontacts.domain.model.contactdata.ContactData
import ch.abwesend.privatecontacts.domain.model.contactdata.ContactDataType
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.view.components.dialogs.EditTextDialog
import ch.abwesend.privatecontacts.view.screens.contactedit.components.ContactDataEditComponents.Companies
import ch.abwesend.privatecontacts.view.screens.contactedit.components.ContactDataEditComponents.EmailAddresses
import ch.abwesend.privatecontacts.view.screens.contactedit.components.ContactDataEditComponents.EventDates
import ch.abwesend.privatecontacts.view.screens.contactedit.components.ContactDataEditComponents.PhoneNumbers
import ch.abwesend.privatecontacts.view.screens.contactedit.components.ContactDataEditComponents.PhysicalAddresses
import ch.abwesend.privatecontacts.view.screens.contactedit.components.ContactDataEditComponents.Relationships
import ch.abwesend.privatecontacts.view.screens.contactedit.components.ContactDataEditComponents.Websites
import ch.abwesend.privatecontacts.view.screens.contactedit.components.ContactEditCommonComponents.ContactCategory
import ch.abwesend.privatecontacts.view.screens.contactedit.components.ContactEditCommonComponents.textFieldModifier
import ch.abwesend.privatecontacts.view.util.addOrReplace
import ch.abwesend.privatecontacts.view.util.createKeyboardAndFocusManager
import kotlin.contracts.ExperimentalContracts

@ExperimentalContracts
@ExperimentalFoundationApi
object ContactEditScreenContent {
    @Composable
    fun ContactEditContent(
        viewModel: ContactEditViewModel,
        contact: IContactEditable,
        settings: ISettingsState,
        modifier: Modifier = Modifier,
    ) {
        val onChanged = { newContact: IContactEditable ->
            viewModel.changeContact(newContact)
        }

        var contactDataWaitingForCustomType: ContactData? by remember { mutableStateOf(null) }
        val customTypeInitialText = contactDataWaitingForCustomType?.type.customValue

        val waitForCustomContactDataType = { contactData: ContactData ->
            if (contactDataWaitingForCustomType != null) {
                logger.warning(
                    "overwriting contact data waiting for custom type: " +
                            "from $contactDataWaitingForCustomType to $contactData",
                )
            }
            contactDataWaitingForCustomType = contactData
        }

        val onCustomTypeDefined = { customValue: String ->
            contactDataWaitingForCustomType?.let { contactData ->
                val newContactData =
                    contactData.changeType(ContactDataType.CustomValue(customValue))
                contact.contactDataSet.addOrReplace(newContactData)
                onChanged(contact)
            }
            contactDataWaitingForCustomType = null
        }

        val scrollState = rememberScrollState()
        val hasWritePermission = remember { viewModel.hasContactWritePermission }
        val allContactGroups by viewModel.allContactGroups.collectAsStateWithLifecycle(initialValue = InactiveResource())

        Column(
            modifier = modifier.verticalScroll(scrollState),
        ) {
            PersonalInformation(contact, onChanged)
            AdditionalInformation(contact, onChanged)

            if (contact.isNew && hasWritePermission) {
                Visibility(contact = contact, onChanged = onChanged)
            }

            PhoneNumbers(
                contact = contact,
                waitForCustomType = waitForCustomContactDataType,
                onChanged = onChanged,
            )
            EmailAddresses(
                contact = contact,
                waitForCustomType = waitForCustomContactDataType,
                onChanged = onChanged,
            )
            PhysicalAddresses(
                contact = contact,
                waitForCustomType = waitForCustomContactDataType,
                onChanged = onChanged,
            )
            Relationships(
                contact = contact,
                waitForCustomType = waitForCustomContactDataType,
                onChanged = onChanged,
            )
            EventDates(
                contact = contact,
                waitForCustomType = waitForCustomContactDataType,
                onChanged = onChanged,
            )
            Websites(
                contact = contact,
                waitForCustomType = waitForCustomContactDataType,
                onChanged = onChanged,
            )
            Companies(
                contact = contact,
                waitForCustomType = waitForCustomContactDataType,
                onChanged = onChanged,
            )

            Groups(contact, onChanged, allContactGroups, viewModel::createContactGroup)
            CallBlocking(contact, settings, onChanged)
            Notes(contact, onChanged)
            Spacer(modifier = Modifier.height(24.dp))

            ContactDataTypeCustomValueDialog(
                visible = contactDataWaitingForCustomType != null,
                initialText = customTypeInitialText,
                hideDialog = { contactDataWaitingForCustomType = null },
                onCustomTypeDefined = onCustomTypeDefined,
            )
        }
    }

    @Composable
    private fun PersonalInformation(
        contact: IContactEditable,
        onChanged: (IContactEditable) -> Unit,
    ) {
        val manager = createKeyboardAndFocusManager()

        ContactCategory(
            categoryTitle = R.string.personal_information,
            icon = Icons.Default.Person,
        ) {
            Column {
                AppTextField(
                    label = { Text(stringResource(id = R.string.first_name)) },
                    value = contact.firstName,
                    onValueChange = { newValue ->
                        contact.firstName = newValue
                        onChanged(contact)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                        capitalization = Words,
                    ),
                    modifier = textFieldModifier,
                )
                AppTextField(
                    label = { Text(stringResource(id = R.string.last_name)) },
                    value = contact.lastName,
                    onValueChange = { newValue ->
                        contact.lastName = newValue
                        onChanged(contact)
                    },
                    singleLine = true,
                    modifier = textFieldModifier,
                    keyboardOptions = KeyboardOptions.Default.copy(capitalization = Words),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            manager.closeKeyboardAndClearFocus()
                        },
                    ),
                )
            }
        }
    }

    @Composable
    private fun AdditionalInformation(
        contact: IContactEditable,
        onChanged: (IContactEditable) -> Unit,
    ) {
        val manager = createKeyboardAndFocusManager()

        ContactCategory(
            categoryTitle = R.string.additional_information,
            icon = Icons.Default.PersonAdd,
            initiallyExpanded = listOf(contact.nickname, contact.middleName, contact.namePrefix, contact.nameSuffix)
                .any { it.isNotEmpty() },
        ) {
            Column {
                when (contact.type) {
                    ContactType.PUBLIC -> Unit // cannot edit nickname on public contacts (bug in ContactStore library)
                    ContactType.SECRET -> {
                        AppTextField(
                            label = { Text(stringResource(id = R.string.nickname)) },
                            value = contact.nickname,
                            onValueChange = { newValue ->
                                contact.nickname = newValue
                                onChanged(contact)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions.Default.copy(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next,
                                capitalization = Words,
                            ),
                            modifier = textFieldModifier,
                        )
                    }
                }

                AppTextField(
                    label = { Text(stringResource(id = R.string.middle_name)) },
                    value = contact.middleName,
                    onValueChange = { newValue ->
                        contact.middleName = newValue
                        onChanged(contact)
                    },
                    singleLine = true,
                    modifier = textFieldModifier,
                    keyboardOptions = KeyboardOptions.Default.copy(capitalization = Words),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            manager.closeKeyboardAndClearFocus()
                        },
                    ),
                )
                AppTextField(
                    label = { Text(stringResource(id = R.string.name_prefix)) },
                    value = contact.namePrefix,
                    onValueChange = { newValue ->
                        contact.namePrefix = newValue
                        onChanged(contact)
                    },
                    singleLine = true,
                    modifier = textFieldModifier,
                    keyboardOptions = KeyboardOptions.Default.copy(capitalization = Words),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            manager.closeKeyboardAndClearFocus()
                        },
                    ),
                )
                AppTextField(
                    label = { Text(stringResource(id = R.string.name_suffix)) },
                    value = contact.nameSuffix,
                    onValueChange = { newValue ->
                        contact.nameSuffix = newValue
                        onChanged(contact)
                    },
                    singleLine = true,
                    modifier = textFieldModifier,
                    keyboardOptions = KeyboardOptions.Default.copy(capitalization = Words),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            manager.closeKeyboardAndClearFocus()
                        },
                    ),
                )
            }
        }
    }

    @Composable
    private fun ContactDataTypeCustomValueDialog(
        visible: Boolean,
        initialText: String,
        hideDialog: () -> Unit,
        onCustomTypeDefined: (String) -> Unit,
    ) {
        if (visible) {
            EditTextDialog(
                title = R.string.define_custom_type,
                label = R.string.type,
                initialValue = initialText,
                onCancel = hideDialog,
                onSave = onCustomTypeDefined,
            )
        }
    }

    private val ContactDataType?.customValue: String
        get() = (this as? ContactDataType.CustomValue)?.customValue.orEmpty()
}
