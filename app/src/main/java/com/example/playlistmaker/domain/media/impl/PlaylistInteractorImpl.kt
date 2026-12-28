package com.example.playlistmaker.domain.media.impl

import com.example.playlistmaker.domain.media.PlaylistInteractor
import com.example.playlistmaker.domain.media.PlaylistRepository
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.models.Track
import kotlinx.coroutines.flow.Flow

class PlaylistInteractorImpl(
    private val repository: PlaylistRepository
) : PlaylistInteractor {
    override suspend fun createPlaylist(playlist: Playlist) {
        repository.createPlaylist(playlist)
    }

    override suspend fun addTrackToPlaylist(track: Track, playlist: Playlist): Boolean {
        if (track.trackId in playlist.trackIds) return false

        val updatedTrackIds = playlist.trackIds + track.trackId
        repository.addTrackToPlaylist(
            track = track,
            playlist = playlist.copy(
                trackIds = updatedTrackIds,
                trackCount = updatedTrackIds.size
            )
        )
        return true
    }

    override fun getPlaylists(): Flow<List<Playlist>> = repository.getPlaylists()
}
