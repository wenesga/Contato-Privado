/*
 * Onde fica a pasta do backup, em uma palavra: Google Drive, Celular ou o nome do app que guarda a pasta.
 * Mostra só o lugar, sem o endereço interno do Android.
 */

package ch.abwesend.privatecontacts.view.screens.importexport.backup

import android.content.Context
import android.net.Uri
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.logging.logger

object BackupFolderName {
    fun describe(context: Context, folderUri: Uri): String? = try {
        val authority = folderUri.authority.orEmpty()
        when {
            authority.startsWith(GOOGLE_DRIVE_AUTHORITY) -> context.getString(R.string.backup_folder_place_drive)
            authority in PHONE_AUTHORITIES -> context.getString(R.string.backup_folder_place_phone)
            else -> context.packageManager.resolveContentProvider(authority, 0)
                ?.loadLabel(context.packageManager)
                ?.toString()
        }
    } catch (exception: Exception) {
        logger.warning("Could not read the place of the backup folder", exception)
        null
    }

    private const val GOOGLE_DRIVE_AUTHORITY = "com.google.android.apps.docs"
    private val PHONE_AUTHORITIES = setOf(
        "com.android.externalstorage.documents",
        "com.android.providers.downloads.documents",
    )
}
