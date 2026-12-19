/*
 * Private Contacts
 * Copyright (c) 2026.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.domain.service.interfaces

import ch.abwesend.privatecontacts.domain.model.importexport.googledrive.GoogleDriveFile
import ch.abwesend.privatecontacts.domain.model.importexport.googledrive.GoogleDriveFolder
import ch.abwesend.privatecontacts.domain.model.result.generic.BinaryResult
import java.io.File

/** Abstracts Google Drive file operations given a valid, authenticated session. */
interface IGoogleDriveRepository {
    suspend fun getAccountEmail(): BinaryResult<String, Exception>

    suspend fun createBackupFolder(): BinaryResult<GoogleDriveFolder, Exception>

    /** @return true if the folder exists and is accessible for read & write. */
    suspend fun hasFolderAccess(folderId: String, folderName: String): BinaryResult<Boolean, Exception>

    suspend fun findExistingFiles(folderId: String, fileName: String): List<GoogleDriveFile>
    suspend fun listAllFiles(folderId: String): List<GoogleDriveFile>
    suspend fun deleteFile(fileId: String): Boolean
    suspend fun uploadFile(folderId: String, localFile: File, mimeType: String): GoogleDriveFile?

    /** arquivos da sincronização, na pasta oculta do aplicativo (exigem autorização com forSync) */
    suspend fun listSyncFiles(): List<GoogleDriveFile>
    suspend fun readSyncFile(fileId: String): String

    /** cria o arquivo quando [fileId] é null */
    suspend fun writeSyncFile(fileId: String?, fileName: String, content: String)
}
