package com.example.playlistmaker.ui.player.activity

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.utils.Utilities
import java.io.File

class PlaylistBottomSheetViewHolder(
    itemView: View,
    private val onPlaylistClicked: (Playlist) -> Unit
) : RecyclerView.ViewHolder(itemView) {
    private val cover: ImageView = itemView.findViewById(R.id.bottomSheetPlaylistCover)
    private val name: TextView = itemView.findViewById(R.id.bottomSheetPlaylistName)
    private val trackCount: TextView = itemView.findViewById(R.id.bottomSheetPlaylistTrackCount)

    fun bind(playlist: Playlist) {
        name.text = playlist.name
        trackCount.text = itemView.resources.getQuantityString(
            R.plurals.playlist_tracks_count,
            playlist.trackCount,
            playlist.trackCount
        )
        itemView.setOnClickListener { onPlaylistClicked(playlist) }

        Glide.with(itemView)
            .load(playlist.coverPath?.let(::File))
            .transform(
                CenterCrop(),
                RoundedCorners(Utilities.dpToPx(2f, itemView.context))
            )
            .placeholder(R.drawable.ic_album_placeholder_312)
            .error(R.drawable.ic_album_placeholder_312)
            .into(cover)
    }
}
