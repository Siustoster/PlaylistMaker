package com.example.playlistmaker.ui.media.view_model

import com.example.playlistmaker.domain.models.Playlist

sealed interface PlaylistState {
    data class Content(val playlists: List<Playlist>) : PlaylistState
    data object Empty : PlaylistState
}
