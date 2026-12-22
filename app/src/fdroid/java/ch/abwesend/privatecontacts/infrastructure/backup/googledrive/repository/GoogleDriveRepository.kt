/*
 * Private Contacts
 * Copyright (c) 2026.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.infrastructure.backup.googledrive.repository

import ch.abwesend.privatecontacts.domain.model.importexport.googledrive.GoogleDriveFile
import ch.abwesend.privatecontacts.domain.service.interfaces.IGoogleDriveRepository

class GoogleDriveRepository : IGoogleDriveRepository {
    private val unsupported get() = UnsupportedOperationException("Google Drive is not available in the F-Droid build")

    override suspend fun listSyncFiles(): List<GoogleDriveFile> = throw unsupported
    override suspend fun readSyncFile(fileId: String): String = throw unsupported
    override suspend fun writeSyncFile(fileId: String?, fileName: String, content: String) = throw unsupported
}
