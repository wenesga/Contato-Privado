/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.contactdetail

import ch.abwesend.privatecontacts.view.components.dialogs.DialogText
import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.logging.logger
import ch.abwesend.privatecontacts.domain.model.contact.IContact
import ch.abwesend.privatecontacts.domain.model.contactdata.Company
import ch.abwesend.privatecontacts.domain.model.contactdata.EmailAddress
import ch.abwesend.privatecontacts.domain.model.contactdata.EventDate
import ch.abwesend.privatecontacts.domain.model.contactdata.PhoneNumber
import ch.abwesend.privatecontacts.domain.model.contactdata.PhysicalAddress
import ch.abwesend.privatecontacts.domain.model.contactdata.Relationship
import ch.abwesend.privatecontacts.domain.model.contactdata.Website
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.view.components.dialogs.OkDialog
import ch.abwesend.privatecontacts.view.components.dialogs.YesNoDialog
import ch.abwesend.privatecontacts.view.model.config.IconButtonConfigGeneric
import ch.abwesend.privatecontacts.view.model.whatsapp.WhatsAppNavigationResult
import ch.abwesend.privatecontacts.view.screens.contactdetail.components.ContactDetailCommonComponents.ContactDataCategory
import ch.abwesend.privatecontacts.view.screens.contactdetail.components.ContactDetailCommonComponents.ContactDataRow
import ch.abwesend.privatecontacts.view.screens.contactdetail.components.ContactDetailCommonComponents.ContactSection
import ch.abwesend.privatecontacts.view.screens.contactdetail.components.ContactDetailCommonComponents.ContactSectionDivider
import ch.abwesend.privatecontacts.view.screens.contactdetail.components.ContactDetailHeader
import ch.abwesend.privatecontacts.view.screens.contactdetail.components.ContactQuickAction
import ch.abwesend.privatecontacts.view.util.contactDataForDisplay
import ch.abwesend.privatecontacts.view.util.joinFilteredGroupsToString
import ch.abwesend.privatecontacts.view.util.navigateToBrowser
import ch.abwesend.privatecontacts.view.util.navigateToDial
import ch.abwesend.privatecontacts.view.util.navigateToEmailClient
import ch.abwesend.privatecontacts.view.util.navigateToLocation
import ch.abwesend.privatecontacts.view.util.navigateToOnlineSearch
import ch.abwesend.privatecontacts.view.util.navigateToSms
import ch.abwesend.privatecontacts.view.util.tryNavigateToWhatsApp

const val UTF_8 = "utf-8"

@ExperimentalFoundationApi
object ContactDetailScreenContent {
    @Composable
    fun ScreenContent(contact: IContact, settings: ISettingsState, modifier: Modifier = Modifier) {
        val scrollState = rememberScrollState()
        Column(modifier = modifier.verticalScroll(state = scrollState)) {
            Header(contact = contact, settings = settings)
            PhoneNumbers(contact = contact, settings = settings)
            EmailAddresses(contact = contact)
            PhysicalAddresses(contact = contact)
            Websites(contact = contact)
            Companies(contact = contact)
            EventDates(contact = contact)
            Relationships(contact = contact)
            ContactGroups(contact = contact)
            Notes(contact = contact)
            PersonalInformation(contact = contact)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    @Composable
    private fun Header(contact: IContact, settings: ISettingsState) {
        val context = LocalContext.current
        val phoneNumber = contact.contactDataForDisplay(addEmptyElement = false) { PhoneNumber.createEmpty(it) }
            .firstOrNull()
        val email = contact.contactDataForDisplay(addEmptyElement = false) { EmailAddress.createEmpty(it) }
            .firstOrNull()

        var whatsAppNumber: PhoneNumber? by remember { mutableStateOf(null) }
        whatsAppNumber?.let { number ->
            WhatsAppConfirmationDialog(context = context, phoneNumber = number) { whatsAppNumber = null }
        }

        // O WhatsApp ocupa o lugar do SMS; o SMS continua no ícone ao lado de cada número.
        // Com os botões de WhatsApp desligados nas configurações, o SMS volta para o topo.
        val messageAction = phoneNumber?.let { number ->
            if (settings.showWhatsAppButtons) {
                ContactQuickAction(
                    R.string.quick_action_whatsapp,
                    ImageVector.vectorResource(R.drawable.whatsapp_icon),
                ) { whatsAppNumber = number }
            } else {
                ContactQuickAction(R.string.quick_action_sms, Icons.AutoMirrored.Default.Chat) {
                    number.navigateToSms(context)
                }
            }
        }
        val phoneActions = phoneNumber?.let { number ->
            listOfNotNull(
                ContactQuickAction(R.string.quick_action_call, Icons.Default.Call) { number.navigateToDial(context) },
                messageAction,
            )
        }.orEmpty()
        val emailAction = email?.let { address ->
            ContactQuickAction(R.string.quick_action_email, Icons.Default.Email) {
                address.navigateToEmailClient(context)
            }
        }

        ContactDetailHeader(contact = contact, quickActions = phoneActions + listOfNotNull(emailAction))
    }

    @Composable
    private fun PersonalInformation(contact: IContact) {
        val entries = listOf(
            R.string.first_name to contact.firstName,
            R.string.last_name to contact.lastName,
            R.string.nickname to contact.nickname,
            R.string.middle_name to contact.middleName,
            R.string.name_prefix to contact.namePrefix,
            R.string.name_suffix to contact.nameSuffix,
        ).filter { (_, value) -> value.isNotEmpty() }

        if (entries.isNotEmpty()) {
            ContactSection(title = R.string.personal_information) {
                entries.forEachIndexed { index, (label, value) ->
                    if (index > 0) {
                        ContactSectionDivider()
                    }
                    ContactDataRow(primaryText = value, secondaryText = stringResource(id = label), textToCopy = value)
                }
            }
        }
    }

    @Composable
    private fun PhoneNumbers(contact: IContact, settings: ISettingsState) {
        val context = LocalContext.current

        val secondaryActionConfigs = listOfNotNull(
            phoneNumberWhatsAppButton(context).takeIf { settings.showWhatsAppButtons },
            IconButtonConfigGeneric<PhoneNumber>(
                label = R.string.send_sms,
                icon = Icons.AutoMirrored.Default.Chat
            ) { phoneNumber -> phoneNumber.navigateToSms(context) },
        )

        ContactDataCategory(
            contact = contact,
            title = PhoneNumber.labelSingular,
            secondaryActionConfigs = secondaryActionConfigs,
            factory = { PhoneNumber.createEmpty(it) },
        ) { phoneNumber -> phoneNumber.navigateToDial(context) }
    }

    @Composable
    private fun phoneNumberWhatsAppButton(context: Context): IconButtonConfigGeneric<PhoneNumber> {
        var phoneNumberToShare: PhoneNumber? by remember { mutableStateOf(null) }
        phoneNumberToShare?.let {
            WhatsAppConfirmationDialog(context = context, phoneNumber = it) {
                phoneNumberToShare = null
            }
        }

        return IconButtonConfigGeneric<PhoneNumber>(
            label = R.string.send_whatsapp_message,
            icon = ImageVector.vectorResource(R.drawable.whatsapp_icon)
        ) { phoneNumber -> phoneNumberToShare = phoneNumber }
    }

    @Composable
    private fun WhatsAppConfirmationDialog(context: Context, phoneNumber: PhoneNumber, closeDialog: () -> Unit) {
        var whatsAppClickCounter: Int by remember { mutableIntStateOf(0) }

        @StringRes var errorMessageRes: Int? by remember { mutableStateOf(null) }
        errorMessageRes?.let { stringRes ->
            OkDialog(
                title = R.string.whatsapp_error_navigation_failed_title,
                text = stringRes,
                okButtonLabel = R.string.close,
            ) { errorMessageRes = null }
        }

        YesNoDialog(
            title = R.string.whatsapp_confirmation_title,
            text = { DialogText(stringResource(id = R.string.whatsapp_confirmation_text)) },
            onNo = { closeDialog() },
            onYes = {
                val result = phoneNumber.tryNavigateToWhatsApp(context, whatsAppClickCounter)
                whatsAppClickCounter++
                when (result) {
                    WhatsAppNavigationResult.NOT_INSTALLED -> errorMessageRes = R.string.whatsapp_error_not_installed
                    WhatsAppNavigationResult.PHONE_NUMBER_INVALID_FORMAT -> errorMessageRes = R.string.whatsapp_error_number_format_invalid
                    WhatsAppNavigationResult.NAVIGATION_FAILED -> errorMessageRes = R.string.whatsapp_error_navigation_failed
                    WhatsAppNavigationResult.SUCCESS -> logger.info("Navigation to whatsapp successful")
                }
                closeDialog()
            },
        )
    }

    @Composable
    private fun EmailAddresses(contact: IContact) {
        val context = LocalContext.current

        ContactDataCategory(
            contact = contact,
            title = EmailAddress.labelSingular,
            factory = { EmailAddress.createEmpty(it) },
        ) { email -> email.navigateToEmailClient(context) }
    }

    @Composable
    private fun PhysicalAddresses(contact: IContact) {
        val context = LocalContext.current

        ContactDataCategory(
            contact = contact,
            title = PhysicalAddress.labelSingular,
            factory = { PhysicalAddress.createEmpty(it) },
        ) { location -> location.navigateToLocation(context) }
    }

    @Composable
    private fun Websites(contact: IContact) {
        val context = LocalContext.current

        ContactDataCategory(
            contact = contact,
            title = Website.labelSingular,
            factory = { Website.createEmpty(it) },
        ) { website -> website.navigateToBrowser(context) }
    }

    @Composable
    private fun Companies(contact: IContact) {
        val context = LocalContext.current

        ContactDataCategory(
            contact = contact,
            title = Company.labelSingular,
            factory = { Company.createEmpty(it) },
        ) { company -> company.navigateToOnlineSearch(context) }
    }

    @Composable
    private fun EventDates(contact: IContact) {
        ContactDataCategory(
            contact = contact,
            title = EventDate.labelSingular,
            factory = { EventDate.createEmpty(it) },
        ) {}
    }

    @Composable
    private fun Relationships(contact: IContact) {
        ContactDataCategory(
            contact = contact,
            title = Relationship.labelSingular,
            factory = { Relationship.createEmpty(it) },
        ) {}
    }

    @Composable
    private fun ContactGroups(contact: IContact) {
        if (contact.contactGroups.isNotEmpty()) {
            val groups = remember(contact) { contact.joinFilteredGroupsToString() }
            TextSection(title = R.string.contact_groups, text = groups)
        }
    }

    @Composable
    private fun Notes(contact: IContact) {
        if (contact.notes.isNotEmpty()) {
            TextSection(title = R.string.notes, text = contact.notes)
        }
    }

    @Composable
    private fun TextSection(@StringRes title: Int, text: String) {
        ContactSection(title = title) {
            ContactDataRow(primaryText = text, textToCopy = text)
        }
    }
}
