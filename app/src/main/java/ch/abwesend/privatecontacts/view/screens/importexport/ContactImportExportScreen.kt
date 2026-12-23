package ch.abwesend.privatecontacts.view.screens.importexport

import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsCategory
import ch.abwesend.privatecontacts.view.screens.settings.SettingsComponents.SettingsEntryDivider
import ch.abwesend.privatecontacts.view.screens.importexport.export.ExportCategoryComponent.ExportEntry
import ch.abwesend.privatecontacts.view.screens.importexport.import.ImportCategoryComponent.ImportEntry
import ch.abwesend.privatecontacts.view.screens.importexport.sync.SyncCategory
import ch.abwesend.privatecontacts.BuildConfig
import ch.abwesend.privatecontacts.domain.util.FlavorConstants
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ch.abwesend.privatecontacts.view.model.screencontext.IContactImportExportScreenContext
import ch.abwesend.privatecontacts.view.routing.Screen.ImportExport
import ch.abwesend.privatecontacts.view.screens.BaseScreen
import ch.abwesend.privatecontacts.domain.settings.Settings
import ch.abwesend.privatecontacts.view.screens.importexport.backup.AutomaticBackupComponent.AutomaticBackupCategory
import kotlin.contracts.ExperimentalContracts

@ExperimentalContracts
object ContactImportExportScreen {
    @Composable
    fun Screen(screenContext: IContactImportExportScreenContext) {
        val scrollState = rememberScrollState()

        BaseScreen(screenContext = screenContext, selectedScreen = ImportExport) { padding ->
            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier
                    .padding(padding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                if (BuildConfig.FLAVOR == FlavorConstants.GOOGLE_PLAY) {
                    SyncCategory()
                }
                AutomaticBackupCategory(
                    permissionProvider = screenContext.permissionProvider,
                    settingsRepository = Settings.repository,
                    currentSettings = screenContext.settings,
                    viewModel = screenContext.settingsViewModel,
                )
                SettingsCategory(titleRes = R.string.backup_file_title) {
                    ImportEntry(screenContext.importViewModel, screenContext.permissionProvider)
                    SettingsEntryDivider()
                    ExportEntry(screenContext.exportViewModel, screenContext.permissionProvider)
                }
            }
        }
    }
}
