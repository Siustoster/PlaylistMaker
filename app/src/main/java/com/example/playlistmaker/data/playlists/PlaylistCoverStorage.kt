package com.example.playlistmaker.data.playlists

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class PlaylistCoverStorage(private val context: Context) {
    suspend fun copyCover(source: String?): String? = withContext(Dispatchers.IO) {
        if (source == null) return@withContext null

        val coversDirectory = File(context.filesDir, "playlist_covers").apply { mkdirs() }
        val destination = File(coversDirectory, "${UUID.randomUUID()}.jpg")

        try {
            context.contentResolver.openInputStream(Uri.parse(source)).use { input ->
                requireNotNull(input) { "Unable to open selected image" }
                FileOutputStream(destination).use { output -> input.copyTo(output) }
            }
            destination.absolutePath
        } catch (error: Throwable) {
            destination.delete()
            throw error
        }
    }

    fun deleteCover(path: String) {
        File(path).delete()
    }
}
