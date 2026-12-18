/*
 * Configurações de detecção de chamadas e de contatos do celular.
 */

package ch.abwesend.privatecontacts.view.screens.settings

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.logging.logger
import ch.abwesend.privatecontacts.domain.model.appearance.SecondTabMode
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.SettingsRepository
import ch.abwesend.privatecontacts.view.components.dialogs.YesNoDialog
import ch.abwesend.privatecontacts.view.initialization.CallPermissionHandler
import ch.abwesend.privatecontacts.view.model.ResDropDownOption
import ch.abwesend.privatecontacts.view.permission.IPermissionProvider
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategory
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCheckbox
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsDropDown
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsEntryDivider
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsPadding
import ch.abwesend.privatecontacts.view.util.getCurrentActivity
import kotlin.contracts.ExperimentalContracts

@ExperimentalContracts
@Composable
internal fun CallDetectionCategory(
    permissionProvider: IPermissionProvider,
    settingsRepository: SettingsRepository,
    currentSettings: ISettingsState,
) {
    var requestPermissions: Boolean by remember { mutableStateOf(false) }

    SettingsCategory(titleRes = R.string.settings_category_call_detection) {
        SettingsCheckbox(
            label = R.string.settings_entry_call_detection,
            description = R.string.settings_entry_call_detection_description,
            value = currentSettings.observeIncomingCalls,
        ) {
            settingsRepository.observeIncomingCalls = it
            settingsRepository.requestIncomingCallPermissions = true
            if (it) { requestPermissions = true }
        }

        SettingsEntryDivider()

        SettingsCheckbox(
            label = R.string.settings_entry_show_calls_on_lockscreen,
            description = R.string.settings_entry_show_calls_on_lockscreen_description,
            value = currentSettings.observeIncomingCalls && currentSettings.showIncomingCallsOnLockScreen,
            enabled = currentSettings.observeIncomingCalls,
        ) { settingsRepository.showIncomingCallsOnLockScreen = it }

        SettingsEntryDivider()

        SettingsCheckbox(
            label = R.string.settings_entry_block_unknown_calls,
            description = R.string.settings_entry_block_unknown_calls_description,
            value = currentSettings.observeIncomingCalls &&
                currentSettings.blockIncomingCallsFromUnknownNumbers,
            enabled = currentSettings.observeIncomingCalls,
        ) { newValue ->
            if (newValue) {
                permissionProvider.contactPermissionHelper.requestAndroidContactPermissions { result ->
                    SettingsScreen.logger.debug("Android contact permissions: $result")
                    settingsRepository.blockIncomingCallsFromUnknownNumbers = result.usable
                }
            } else {
                settingsRepository.blockIncomingCallsFromUnknownNumbers = false
            }
        }

        SettingsEntryDivider()

        SettingsCheckbox(
            label = R.string.settings_entry_allow_blocking_contacts,
            description = R.string.block_contact_info_text,
            value = currentSettings.observeIncomingCalls && currentSettings.allowBlockingContacts,
            enabled = currentSettings.observeIncomingCalls,
        ) { settingsRepository.allowBlockingContacts = it }
    }

    if (requestPermissions) {
        getCurrentActivity()?.CallPermissionHandler(
            settings = currentSettings,
            permissionHelper = permissionProvider.callPermissionHelper,
            roleHelper = permissionProvider.callScreeningRoleHelper,
        ) {
            requestPermissions = false
        } ?: SettingsScreen.logger.warning("Activity not found: cannot ask for permissions")
    }
}

@ExperimentalContracts
@Composable
internal fun CallDetectionCategoryDummy() {
    SettingsCategory(titleRes = R.string.settings_category_call_detection) {
        SettingsPadding { Text(text = stringResource(id = R.string.settings_category_call_detection_excuse)) }
    }
}

@ExperimentalContracts
@Composable
internal fun AndroidContactsCategory(
    permissionProvider: IPermissionProvider,
    settingsRepository: SettingsRepository,
    currentSettings: ISettingsState,
) {
    var showThirdPartyWarningDialog by remember { mutableStateOf(false) }

    // TODO this will be automatically set to true in some cases when the user grants the permission
    //   probably that is not desired in some/most cases...
    SettingsCategory(
        titleRes = R.string.settings_category_contacts
    ) {
        val secondTabOptions = remember {
            SecondTabMode.entries.map { ResDropDownOption(labelRes = it.labelRes, value = it) }
        }

        SettingsCheckbox(
            label = R.string.settings_entry_show_android_contacts,
            description = R.string.settings_entry_show_android_contacts_description,
            value = currentSettings.showAndroidContacts,
        ) { newValue -> onShowAndroidContactsChanged(permissionProvider, settingsRepository, newValue) }

        SettingsEntryDivider()

        SettingsCheckbox(
            label = R.string.settings_entry_show_third_party_contact_accounts,
            description = R.string.settings_entry_show_third_party_contact_accounts_description,
            value = currentSettings.showThirdPartyContactAccounts,
            enabled = currentSettings.showAndroidContacts,
        ) { newValue ->
            if (newValue) {
                showThirdPartyWarningDialog = true
            } else {
                settingsRepository.showThirdPartyContactAccounts = false
            }
        }

        SettingsEntryDivider()

        SettingsDropDown(
            label = R.string.settings_entry_second_tab,
            description = R.string.settings_entry_second_tab_description,
            value = currentSettings.secondTabMode,
            options = secondTabOptions,
            enabled = currentSettings.showAndroidContacts, // second tab is not shown, otherwise
            onValueChanged = { settingsRepository.secondTabMode = it },
        )
    }

    if (showThirdPartyWarningDialog) {
        YesNoDialog(
            title = R.string.settings_entry_show_third_party_accounts_warning_dialog_title,
            text = R.string.settings_entry_show_third_party_accounts_warning_dialog_message,
            onYes = {
                settingsRepository.showThirdPartyContactAccounts = true
                showThirdPartyWarningDialog = false
            },
            onNo = {
                showThirdPartyWarningDialog = false
            },
        )
    }
}

@ExperimentalContracts
internal fun onShowAndroidContactsChanged(
    permissionProvider: IPermissionProvider,
    settingsRepository: SettingsRepository,
    newValue: Boolean,
) {
    if (newValue) {
        permissionProvider.contactPermissionHelper.requestAndroidContactPermissions { result ->
            SettingsScreen.logger.debug("Android contact permissions: $result")
            settingsRepository.showAndroidContacts = result.usable
        }
    } else {
        settingsRepository.showAndroidContacts = false
    }
}
