/*
 * Private Contacts
 * Copyright (c) 2026.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.domain.service.interfaces

import ch.abwesend.privatecontacts.domain.model.importexport.googledrive.GoogleDriveFile

/** Abstracts Google Drive file operations given a valid, authenticated session. */
interface IGoogleDriveRepository {
    /** arquivos da sincronização, na pasta oculta do aplicativo (exigem autorização) */
    suspend fun listSyncFiles(): List<GoogleDriveFile>
    suspend fun readSyncFile(fileId: String): String

    /** cria o arquivo quando [fileId] é null */
    suspend fun writeSyncFile(fileId: String?, fileName: String, content: String)
}
