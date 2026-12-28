package com.example.playlistmaker.ui.media.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.media.PlaylistInteractor
import kotlinx.coroutines.launch

class PlaylistViewModel(
    playlistInteractor: PlaylistInteractor
) : ViewModel() {
    private val mutableState = MutableLiveData<PlaylistState>(PlaylistState.Empty)
    val state: LiveData<PlaylistState> = mutableState

    init {
        viewModelScope.launch {
            playlistInteractor.getPlaylists().collect { playlists ->
                mutableState.value = if (playlists.isEmpty()) {
                    PlaylistState.Empty
                } else {
                    PlaylistState.Content(playlists)
                }
            }
        }
    }
}