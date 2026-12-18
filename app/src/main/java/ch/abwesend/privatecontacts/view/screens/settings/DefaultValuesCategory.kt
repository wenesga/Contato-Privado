/*
 * Configurações dos valores padrão: tipo de contato, conta e versão do vCard.
 */

package ch.abwesend.privatecontacts.view.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.logging.logger
import ch.abwesend.privatecontacts.domain.model.contact.ContactType
import ch.abwesend.privatecontacts.domain.model.importexport.VCardVersion
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.SettingsRepository
import ch.abwesend.privatecontacts.view.components.inputs.AccountSelectionDropDownField
import ch.abwesend.privatecontacts.view.model.ResDropDownOption
import ch.abwesend.privatecontacts.view.permission.IPermissionProvider
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategory
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsDropDown
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsEntryDivider
import kotlin.contracts.ExperimentalContracts

@ExperimentalContracts
@Composable
internal fun DefaultValuesCategory(
    permissionProvider: IPermissionProvider,
    settingsRepository: SettingsRepository,
    currentSettings: ISettingsState,
) {
    SettingsCategory(titleRes = R.string.settings_category_default_values) {
        DefaultContactTypeField(permissionProvider, settingsRepository, currentSettings)
        SettingsEntryDivider()
        DefaultContactAccountField(settingsRepository, currentSettings)
        SettingsEntryDivider()
        DefaultVCardVersionField(settingsRepository, currentSettings)
    }
}

@ExperimentalContracts
@Composable
internal fun DefaultContactTypeField(
    permissionProvider: IPermissionProvider,
    settingsRepository: SettingsRepository,
    currentSettings: ISettingsState,
) {
    val contactTypeOptions = remember {
        ContactType.entries.map { ResDropDownOption(labelRes = it.label, value = it) }
    }
    var requestPermissionsFor: ContactType? by remember { mutableStateOf(null) }

    SettingsDropDown(
        label = R.string.settings_entry_default_contact_type,
        description = R.string.settings_entry_default_contact_type_description,
        value = currentSettings.defaultContactType,
        options = contactTypeOptions,
        onValueChanged = {
            if (!it.androidPermissionRequired) {
                settingsRepository.defaultContactType = it
            } else {
                requestPermissionsFor = it
            }
        },
    )

    val targetType = requestPermissionsFor
    if (targetType != null) {
        permissionProvider.contactPermissionHelper.requestAndroidContactPermissions {
            SettingsScreen.logger.debug("Android contact permissions: $it")
            requestPermissionsFor = null
            if (it.usable) {
                settingsRepository.defaultContactType = targetType
            }
        }
    }
}

@ExperimentalContracts
@Composable
internal fun DefaultContactAccountField(
    settingsRepository: SettingsRepository,
    currentSettings: ISettingsState,
) {
    AccountSelectionDropDownField(
        settings = settingsRepository,
        selectedAccount = currentSettings.defaultExternalContactAccount,
        onValueChanged = { settingsRepository.defaultExternalContactAccount = it },
    ) { options, selectedOption, onOptionSelected ->
        SettingsDropDown(
            label = R.string.settings_entry_default_external_contact_account,
            description = R.string.settings_entry_default_external_contact_account_description,
            value = selectedOption.value,
            options = options,
            onValueChanged = onOptionSelected,
        )
    }
}

@ExperimentalContracts
@Composable
internal fun DefaultVCardVersionField(settingsRepository: SettingsRepository, currentSettings: ISettingsState) {
    val options = remember {
        VCardVersion.entries.map { ResDropDownOption(labelRes = it.label, value = it) }
    }

    SettingsDropDown(
        label = R.string.settings_entry_default_vcard_version,
        description = R.string.settings_entry_default_vcard_version_description,
        value = currentSettings.defaultVCardVersion,
        options = options,
        onValueChanged = { settingsRepository.defaultVCardVersion = it },
    )
}
