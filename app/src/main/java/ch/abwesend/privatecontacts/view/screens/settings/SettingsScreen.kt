/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.screens.settings

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.settings.AppLanguage
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.Settings
import ch.abwesend.privatecontacts.domain.settings.SettingsRepository
import ch.abwesend.privatecontacts.domain.util.callIdentificationPossible
import ch.abwesend.privatecontacts.view.model.ResDropDownOption
import ch.abwesend.privatecontacts.view.model.screencontext.ISettingsScreenContext
import ch.abwesend.privatecontacts.view.routing.Screen
import ch.abwesend.privatecontacts.view.routing.Screen.Settings as SettingsRoute
import ch.abwesend.privatecontacts.view.screens.BaseScreen
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategory
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategorySpacer
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCheckbox
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsDropDown
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsEntryDivider
import ch.abwesend.privatecontacts.view.util.tryChangeAppLanguage
import kotlin.contracts.ExperimentalContracts

@ExperimentalContracts
object SettingsScreen {
    @Composable
    fun Screen(screenContext: ISettingsScreenContext) {
        val settingsRepository = Settings.repository
        val currentSettings = screenContext.settings
        val permissionProvider = screenContext.permissionProvider

        val scrollState = rememberScrollState()

        val callDetectionPossible = remember { callIdentificationPossible }

        LaunchedEffect(Unit) {
            screenContext.settingsViewModel.initialize(settingsRepository)
        }

        var openPage: SettingsPage? by rememberSaveable { mutableStateOf(null) }
        BackHandler(enabled = openPage != null) { openPage = null }

        BaseScreen(
            screenContext = screenContext,
            selectedScreen = SettingsRoute,
            onBackClick = openPage?.let { { openPage = null } },
        ) { padding ->
            AnimatedContent(
                targetState = openPage,
                transitionSpec = {
                    val opening = targetState != null
                    val spec = tween<IntOffset>(durationMillis = 320, easing = FastOutSlowInEasing)
                    if (opening) {
                        (slideInHorizontally(spec) { it } togetherWith slideOutHorizontally(spec) { -it / 5 })
                            .apply { targetContentZIndex = 1f }
                    } else {
                        (slideInHorizontally(spec) { -it / 5 } togetherWith slideOutHorizontally(spec) { it })
                            .apply { targetContentZIndex = 0f }
                    }
                },
                label = "settingsPage",
                modifier = Modifier.padding(padding),
            ) { page ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .verticalScroll(if (page == null) scrollState else rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    if (page == null) SettingsHome(
                        currentSettings = currentSettings,
                        onOpenPage = { openPage = it },
                        onOpenBackup = { screenContext.navigateToSelfInitializingScreen(Screen.ImportExport) },
                        onOpenGroups = { screenContext.navigateToSelfInitializingScreen(Screen.ContactGroups) },
                        onOpenAbout = { screenContext.navigateToSelfInitializingScreen(Screen.AboutTheApp) },
                    )
                    else SettingsPageContent(page, screenContext, callDetectionPossible)
                    SettingsCategorySpacer() // makes sure the last card is not cut off
                }
            }
        }
    }

    @Composable
    private fun SettingsPageContent(
        page: SettingsPage,
        screenContext: ISettingsScreenContext,
        callDetectionPossible: Boolean,
    ) {
        val settingsRepository = Settings.repository
        val currentSettings = screenContext.settings
        val permissionProvider = screenContext.permissionProvider

        when (page) {
            SettingsPage.THEME -> ThemeCategory(settingsRepository, currentSettings)
            SettingsPage.DISPLAY -> UxCategory(settingsRepository, currentSettings, screenContext::refreshSettingsScreen)
            SettingsPage.CALLS ->
                if (callDetectionPossible) CallDetectionCategory(
                    permissionProvider = permissionProvider,
                    settingsRepository = settingsRepository,
                    currentSettings = currentSettings,
                )
                else CallDetectionCategoryDummy()
            SettingsPage.ANDROID_CONTACTS -> AndroidContactsCategory(
                permissionProvider = permissionProvider,
                settingsRepository = settingsRepository,
                currentSettings = currentSettings,
            )
            SettingsPage.DEFAULTS -> DefaultValuesCategory(permissionProvider, settingsRepository, currentSettings)
            SettingsPage.SECURITY -> SecurityCategory(settingsRepository, currentSettings)
            SettingsPage.PRIVACY -> PrivacyCategory(settingsRepository, currentSettings, screenContext.settingsViewModel)
        }
    }

    @Composable
    private fun UxCategory(
        settingsRepository: SettingsRepository,
        currentSettings: ISettingsState,
        refreshScreen: () -> Unit,
    ) {
        SettingsCategory(titleRes = R.string.settings_category_ux) {
            val showAppLanguageField = remember { Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU }
            if (showAppLanguageField) {
                val context = LocalContext.current

                val appLanguageOptions = remember {
                    AppLanguage.entries.map {
                        ResDropDownOption(
                            labelRes = it.labelRes,
                            value = it,
                        )
                    }
                }

                SettingsDropDown(
                    label = R.string.settings_entry_app_language,
                    description = null,
                    value = currentSettings.appLanguage,
                    options = appLanguageOptions,
                    onValueChanged = {
                        settingsRepository.appLanguage = it
                        context.tryChangeAppLanguage(language = it)
                        refreshScreen()
                    },
                )
            }

            SettingsEntryDivider()

            SettingsCheckbox(
                label = R.string.settings_entry_order_by_first_name,
                description = null,
                value = currentSettings.orderByFirstName,
                onValueChanged = { settingsRepository.orderByFirstName = it },
            )
            SettingsEntryDivider()

            SettingsCheckbox(
                label = R.string.settings_entry_show_contact_types_on_contact_list,
                description = null,
                value = currentSettings.showContactTypeInList,
                onValueChanged = { settingsRepository.showContactTypeInList = it },
            )

            SettingsEntryDivider()

            SettingsCheckbox(
                label = R.string.settings_entry_show_whatsapp_buttons,
                description = R.string.settings_entry_show_whatsapp_buttons_description,
                value = currentSettings.showWhatsAppButtons,
                onValueChanged = { settingsRepository.showWhatsAppButtons = it },
            )
        }
    }
}
