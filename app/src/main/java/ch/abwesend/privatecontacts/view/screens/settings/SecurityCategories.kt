/*
 * Configurações de segurança (autenticação) e de privacidade.
 */

package ch.abwesend.privatecontacts.view.screens.settings

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.SettingsRepository
import ch.abwesend.privatecontacts.view.components.dialogs.OkDialog
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.CANCELLED
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.DENIED
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.ERROR
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.NOT_AUTHENTICATED
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.NO_DEVICE_AUTHENTICATION_REGISTERED
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.SUCCESS
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategory
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCheckbox
import ch.abwesend.privatecontacts.view.util.authenticateWithBiometrics
import ch.abwesend.privatecontacts.view.util.canUseBiometrics
import ch.abwesend.privatecontacts.view.util.getCurrentActivity
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlin.contracts.ExperimentalContracts

@ExperimentalContracts
@Composable
internal fun SecurityCategory(settingsRepository: SettingsRepository, currentSettings: ISettingsState) {
    SettingsCategory(titleRes = R.string.settings_category_security) {
        AuthenticationField(settingsRepository, currentSettings)
    }
}

@ExperimentalContracts
@Composable
internal fun AuthenticationField(settingsRepository: SettingsRepository, currentSettings: ISettingsState) {
    var errorDialogTextRes: Int? by remember { mutableStateOf(null) }
    var fieldEnabled: Boolean by remember { mutableStateOf(true) }

    val activity = getCurrentActivity() ?: return
    val coroutineScope = rememberCoroutineScope()
    val confirmationTitle = stringResource(R.string.enable_authentication_confirmation_title)
    val confirmationDescription = stringResource(R.string.authentication_registration_prompt_description)

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val canEnableAuthentication = activity.canUseBiometrics()
        fieldEnabled = canEnableAuthentication

        if (!canEnableAuthentication) {
            settingsRepository.authenticationRequired = false
        }
    }

    val onValueChanged: (Boolean) -> Unit = { newValue ->
        coroutineScope.launch {
            val authenticationStatus = authenticateWithBiometrics(
                activity,
                confirmationTitle,
                confirmationDescription,
            ).firstOrNull()

            if (authenticationStatus == null) {
                errorDialogTextRes = R.string.authentication_registration_error_unknown
            } else if (authenticationStatus.canEnableAuthentication) {
                settingsRepository.authenticationRequired = newValue
            } else {
                errorDialogTextRes = authenticationStatus.authenticationErrorTextRes
            }
        }
    }

    SettingsCheckbox(
        label = R.string.settings_entry_enable_authentication,
        description = R.string.settings_entry_enable_authentication_description,
        enabled = fieldEnabled,
        value = currentSettings.authenticationRequired,
        onValueChanged = onValueChanged,
    )

    errorDialogTextRes?.let {
        OkDialog(
            title = R.string.authentication_registration_failed_title,
            text = it,
        ) { errorDialogTextRes = null }
    }
}

@ExperimentalContracts
@Composable
internal fun PrivacyCategory(
    settingsRepository: SettingsRepository,
    currentSettings: ISettingsState,
    viewModel: SettingsViewModel,
) {
    val context = LocalContext.current
    SettingsCategory(titleRes = R.string.settings_category_privacy) {
        SettingsCheckbox(
            label = R.string.settings_entry_use_alternative_icon,
            description = R.string.settings_entry_use_alternative_icon_info_dialog_text,
            value = currentSettings.useAlternativeAppIcon,
            onValueChanged = {
                settingsRepository.useAlternativeAppIcon = it
                val success = viewModel.changeLauncherAppearance(it)
                showAppearanceChangeResultToast(context, success)
            },
        )
    }
}

private val AuthenticationStatus.canEnableAuthentication: Boolean
    get() = when (this) {
        SUCCESS -> true
        NO_DEVICE_AUTHENTICATION_REGISTERED, CANCELLED, NOT_AUTHENTICATED, DENIED, ERROR -> false
    }

private val AuthenticationStatus.authenticationErrorTextRes: Int?
    get() = when (this) {
        SUCCESS -> null
        CANCELLED -> null
        NO_DEVICE_AUTHENTICATION_REGISTERED -> R.string.authentication_registration_error_none_registered
        DENIED -> R.string.authentication_failed
        NOT_AUTHENTICATED, ERROR -> R.string.authentication_registration_error_unknown
    }

private fun showAppearanceChangeResultToast(context: Context, success: Boolean) {
    val message = if (success) R.string.settings_use_alternative_icon_and_name_success_confirmation
    else R.string.settings_use_alternative_icon_and_name_failure_confirmation
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
