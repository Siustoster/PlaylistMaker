package com.example.playlistmaker.domain.media

import com.example.playlistmaker.domain.models.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistInteractor {
    suspend fun createPlaylist(playlist: Playlist)
    suspend fun addTrackToPlaylist(trackId: String, playlist: Playlist): Boolean
    fun getPlaylists(): Flow<List<Playlist>>
}
