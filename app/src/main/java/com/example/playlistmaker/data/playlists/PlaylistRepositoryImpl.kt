package com.example.playlistmaker.data.playlists

import com.example.playlistmaker.data.db.dao.PlaylistDao
import com.example.playlistmaker.data.db.entity.PlaylistEntity
import com.example.playlistmaker.domain.media.PlaylistRepository
import com.example.playlistmaker.domain.models.Playlist
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaylistRepositoryImpl(
    private val playlistDao: PlaylistDao,
    private val coverStorage: PlaylistCoverStorage,
    private val gson: Gson
) : PlaylistRepository {
    override suspend fun createPlaylist(playlist: Playlist) {
        val coverPath = coverStorage.copyCover(playlist.coverPath)
        val entity = PlaylistEntity(
            name = playlist.name,
            description = playlist.description,
            coverPath = coverPath,
            trackIds = gson.toJson(playlist.trackIds),
            trackCount = playlist.trackCount
        )

        try {
            playlistDao.insertPlaylist(entity)
        } catch (error: Throwable) {
            coverPath?.let(coverStorage::deleteCover)
            throw error
        }
    }

    override suspend fun updatePlaylist(playlist: Playlist) {
        playlistDao.updatePlaylist(
            PlaylistEntity(
                id = playlist.id,
                name = playlist.name,
                description = playlist.description,
                coverPath = playlist.coverPath,
                trackIds = gson.toJson(playlist.trackIds),
                trackCount = playlist.trackCount
            )
        )
    }

    override fun getPlaylists(): Flow<List<Playlist>> =
        playlistDao.getPlaylists().map { playlists -> playlists.map(::toDomain) }

    private fun toDomain(entity: PlaylistEntity): Playlist {
        val trackIds = gson.fromJson<List<String>>(
            entity.trackIds,
            object : TypeToken<List<String>>() {}.type
        ) ?: emptyList()

        return Playlist(
            id = entity.id,
            name = entity.name,
            description = entity.description,
            coverPath = entity.coverPath,
            trackIds = trackIds,
            trackCount = entity.trackCount
        )
    }
}
