package com.example.playlistmaker.data.playlists

import androidx.room.withTransaction
import com.example.playlistmaker.data.db.AppDatabase
import com.example.playlistmaker.data.db.dao.PlaylistDao
import com.example.playlistmaker.data.db.dao.PlaylistTrackDao
import com.example.playlistmaker.data.db.entity.PlaylistEntity
import com.example.playlistmaker.data.db.entity.PlaylistTrackEntity
import com.example.playlistmaker.domain.media.PlaylistRepository
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.models.Track
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaylistRepositoryImpl(
    private val appDatabase: AppDatabase,
    private val playlistDao: PlaylistDao,
    private val playlistTrackDao: PlaylistTrackDao,
    private val coverStorage: PlaylistCoverStorage,
    private val gson: Gson
) : PlaylistRepository {
    override suspend fun createPlaylist(playlist: Playlist) {
        val coverPath = coverStorage.copyCover(playlist.coverPath)
        val entity = playlist.copy(coverPath = coverPath).toEntity()

        try {
            playlistDao.insertPlaylist(entity)
        } catch (error: Throwable) {
            coverPath?.let(coverStorage::deleteCover)
            throw error
        }
    }

    override suspend fun updatePlaylist(playlist: Playlist) {
        playlistDao.updatePlaylist(playlist.toEntity())
    }

    override suspend fun addTrackToPlaylist(track: Track, playlist: Playlist) {
        appDatabase.withTransaction {
            playlistTrackDao.insertTrack(track.toEntity())
            playlistDao.updatePlaylist(playlist.toEntity())
        }
    }

    override fun getPlaylists(): Flow<List<Playlist>> =
        playlistDao.getPlaylists().map { playlists -> playlists.map(::toDomain) }

    private fun Playlist.toEntity() = PlaylistEntity(
        id = id,
        name = name,
        description = description,
        coverPath = coverPath,
        trackIds = gson.toJson(trackIds),
        trackCount = trackCount
    )

    private fun Track.toEntity() = PlaylistTrackEntity(
        trackId = trackId,
        trackName = trackName,
        artistName = artistName,
        trackTime = trackTime,
        artworkUrl100 = artworkUrl100,
        collectionName = collectionName,
        releaseDate = releaseDate,
        primaryGenreName = primaryGenreName,
        country = country,
        previewUrl = previewUrl
    )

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
