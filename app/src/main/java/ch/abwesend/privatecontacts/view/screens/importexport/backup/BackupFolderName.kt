/*
 * Nome legível da pasta do backup: o lugar (o app que guarda a pasta, como Drive ou o armazenamento
 * do celular) e o nome da pasta, no lugar do endereço interno do Android.
 */

package ch.abwesend.privatecontacts.view.screens.importexport.backup

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.logging.logger

object BackupFolderName {
    fun describe(context: Context, folderUri: Uri): String? = try {
        val folderName = DocumentFile.fromTreeUri(context, folderUri)?.name
        val placeName = folderUri.authority?.let { authority ->
            context.packageManager.resolveContentProvider(authority, 0)
                ?.loadLabel(context.packageManager)
                ?.toString()
        }
        when {
            folderName == null -> placeName
            placeName == null -> folderName
            else -> context.getString(R.string.backup_folder_description, placeName, folderName)
        }
    } catch (exception: Exception) {
        logger.warning("Could not read the name of the backup folder", exception)
        null
    }
}
