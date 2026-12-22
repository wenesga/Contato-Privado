/*
 * Private Contacts
 * Copyright (c) 2026.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.infrastructure.backup.googledrive.repository

import com.google.api.client.http.ByteArrayContent
import ch.abwesend.privatecontacts.domain.lib.coroutine.IDispatchers
import ch.abwesend.privatecontacts.domain.model.importexport.googledrive.GoogleDriveFile
import ch.abwesend.privatecontacts.domain.service.interfaces.IGoogleDriveRepository
import ch.abwesend.privatecontacts.domain.util.injectAnywhere
import com.google.api.services.drive.Drive
import kotlinx.coroutines.withContext
import com.google.api.services.drive.model.File as DriveFile

class GoogleDriveRepository(private val drive: Drive) : IGoogleDriveRepository {
    private val dispatchers: IDispatchers by injectAnywhere()

    companion object {
        private const val APP_DATA_FOLDER = "appDataFolder"
    }

    override suspend fun listSyncFiles(): List<GoogleDriveFile> = withContext(dispatchers.io) {
        drive.files().list()
            .setSpaces(APP_DATA_FOLDER)
            .setFields("files(id, name)")
            .setPageSize(100)
            .execute()
            .files
            .orEmpty()
            .map { GoogleDriveFile(it.id, it.name) }
    }

    override suspend fun readSyncFile(fileId: String): String = withContext(dispatchers.io) {
        drive.files().get(fileId).executeMediaAsInputStream().use { it.readBytes().decodeToString() }
    }

    override suspend fun writeSyncFile(fileId: String?, fileName: String, content: String) {
        withContext(dispatchers.io) {
            val jsonContent = ByteArrayContent("application/json", content.encodeToByteArray())
            if (fileId == null) {
                val metadata = DriveFile().apply {
                    name = fileName
                    parents = listOf(APP_DATA_FOLDER)
                }
                drive.files().create(metadata, jsonContent).setFields("id").execute()
            } else {
                drive.files().update(fileId, DriveFile(), jsonContent).setFields("id").execute()
            }
        }
    }
}
