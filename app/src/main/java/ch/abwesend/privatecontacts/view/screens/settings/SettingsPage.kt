/*
 * Páginas da tela de Configurações: cada página é um assunto aberto a partir da lista principal.
 */

package ch.abwesend.privatecontacts.view.screens.settings

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.ui.graphics.vector.ImageVector
import ch.abwesend.privatecontacts.R

enum class SettingsPage(@param:StringRes val titleRes: Int, val icon: ImageVector) {
    THEME(R.string.settings_category_theme, Icons.Outlined.Palette),
    DISPLAY(R.string.settings_category_ux, Icons.Outlined.Visibility),
    CALLS(R.string.settings_category_call_detection, Icons.Outlined.Call),
    ANDROID_CONTACTS(R.string.settings_category_contacts, Icons.Outlined.Contacts),
    DEFAULTS(R.string.settings_category_default_values, Icons.Outlined.Tune),
    SECURITY(R.string.settings_category_security, Icons.Outlined.Lock),
    BACKUP(R.string.settings_category_periodic_backup, Icons.Outlined.Backup),
    PRIVACY(R.string.settings_category_privacy, Icons.Outlined.PrivacyTip),
}
