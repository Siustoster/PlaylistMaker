package com.example.playlistmaker.ui.media.view_model

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.media.PlaylistInteractor
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.utils.SingleLiveEvent
import kotlinx.coroutines.launch

class NewPlaylistViewModel(
    private val playlistInteractor: PlaylistInteractor
) : ViewModel() {
    private val mutableCoverUri = MutableLiveData<Uri>()
    val coverUri: LiveData<Uri> = mutableCoverUri

    private val mutablePlaylistCreated = SingleLiveEvent<String>()
    val playlistCreated: LiveData<String> = mutablePlaylistCreated

    private val mutableCreationError = SingleLiveEvent<Unit>()
    val creationError: LiveData<Unit> = mutableCreationError

    private var isSaving = false

    fun onCoverSelected(uri: Uri) {
        mutableCoverUri.value = uri
    }

    fun createPlaylist(name: String, description: String) {
        if (name.isBlank() || isSaving) return

        isSaving = true
        viewModelScope.launch {
            try {
                playlistInteractor.createPlaylist(
                    Playlist(
                        name = name.trim(),
                        description = description.trim(),
                        coverPath = mutableCoverUri.value?.toString()
                    )
                )
                mutablePlaylistCreated.value = name.trim()
            } catch (error: Exception) {
                mutableCreationError.value = Unit
            } finally {
                isSaving = false
            }
        }
    }
}
