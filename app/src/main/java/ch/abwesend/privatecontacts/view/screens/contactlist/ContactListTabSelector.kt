/*
 * Troca entre as listas Secretos e Públicos (toque na aba ou gesto), pedindo a permissão quando a lista precisa dela.
 */

package ch.abwesend.privatecontacts.view.screens.contactlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ch.abwesend.privatecontacts.view.permission.IPermissionProvider

@Composable
fun rememberContactListTabSelector(
    viewModel: ContactListViewModel,
    permissions: IPermissionProvider,
): (ContactListTab) -> Unit {
    var tabRequiringPermission: ContactListTab? by remember { mutableStateOf(null) }

    tabRequiringPermission?.let { tab ->
        permissions.contactPermissionHelper.requestAndroidContactPermissions {
            tabRequiringPermission = null
            if (it.usable) {
                viewModel.selectTab(tab)
            }
        }
    }

    return { tab ->
        if (tab.requiresPermission) {
            tabRequiringPermission = tab
        } else {
            viewModel.selectTab(tab)
        }
    }
}
