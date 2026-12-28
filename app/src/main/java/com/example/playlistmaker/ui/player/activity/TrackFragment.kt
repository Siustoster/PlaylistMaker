package com.example.playlistmaker.ui.player.activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.os.BundleCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.FragmentTrackBinding
import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.ui.player.view_model.PlayerViewModel
import com.example.playlistmaker.utils.Utilities
import com.google.android.material.bottomsheet.BottomSheetBehavior
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.getValue

class TrackFragment : Fragment() {
    companion object {
        private const val ARG_TRACK = "track"
        fun createArgs(
            track: Track
        ): Bundle = bundleOf(
            ARG_TRACK to track
        )

    }

    private lateinit var binding: FragmentTrackBinding
    private val viewModel: PlayerViewModel by viewModel()
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<LinearLayout>
    private lateinit var playlistsAdapter: PlaylistBottomSheetAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentTrackBinding.inflate(inflater, container, false)
        return binding.root
    }




    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val track = BundleCompat.getParcelable(requireArguments(), ARG_TRACK, Track::class.java)?:return
        bindTrack(track)
        setupBottomSheet(track)

        observeViewModel()

        binding.trackBackArrow.setOnClickListener {
            findNavController().navigateUp()
        }
        binding.playButton.setOnClickListener { viewModel.togglePlayback() }
        viewModel.prepare(track)
        binding.trackFavButton.setOnClickListener {
           viewModel.onFavClicked(track)
        }

    }

    private fun setupBottomSheet(track: Track) {
        playlistsAdapter = PlaylistBottomSheetAdapter(emptyList()) { playlist ->
            viewModel.onPlaylistClicked(track, playlist)
        }
        binding.playlistsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.playlistsRecyclerView.adapter = playlistsAdapter

        binding.playlistsBottomSheet.isSaveEnabled = false
        binding.playlistsBottomSheet.isSaveFromParentEnabled = false
        bottomSheetBehavior = BottomSheetBehavior.from(binding.playlistsBottomSheet).apply {
            state = BottomSheetBehavior.STATE_HIDDEN
        }

        val backPressedCallback = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            backPressedCallback
        )

        bottomSheetBehavior.addBottomSheetCallback(
            object : BottomSheetBehavior.BottomSheetCallback() {
                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    val isHidden = newState == BottomSheetBehavior.STATE_HIDDEN
                    binding.overlay.isVisible = !isHidden
                    backPressedCallback.isEnabled = !isHidden
                }

                override fun onSlide(bottomSheet: View, slideOffset: Float) {
                    binding.overlay.alpha = (slideOffset + 1f).coerceIn(0f, 1f)
                }
            }
        )

        binding.playlistsBottomSheet.post {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        }

        binding.addToPlaylistButton.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        }
        binding.overlay.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        }
        binding.bottomSheetNewPlaylistButton.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
            findNavController().navigate(R.id.action_trackFragment_to_newPlaylistFragment)
        }
    }

    private fun bindTrack(track: Track) {
        binding.taTrackName.text = track.trackName
        binding.authorName.text = track.artistName
        binding.trackLength.text = formatDuration(track.trackTime)

        binding.albumGroup.isVisible = !track.collectionName.isNullOrBlank()
        binding.albumName.text = track.collectionName

        binding.countryGroup.isVisible = !track.country.isNullOrBlank()
        binding.country.text = track.country

        binding.genreGroup.isVisible = !track.primaryGenreName.isNullOrBlank()
        binding.genre.text = track.primaryGenreName

        binding.yearGroup.isVisible = !track.releaseDate.isNullOrBlank()
        binding.year.text = formatYear(track.releaseDate)

        Glide.with(binding.albumCover)
            .load(track.artworkUrl100?.replaceAfterLast('/', "512x512bb.jpg"))
            .centerInside()
            .transform(RoundedCorners(Utilities.dpToPx(8f, binding.albumCover.context)))
            .placeholder(R.drawable.ic_album_placeholder_312)
            .into(binding.albumCover)

        binding.trackFavButton.setImageResource(
            if (track.isFavorite) R.drawable.ic_fav_button_active_51
            else R.drawable.ic_fav_button_51
        )
    }

    private fun formatDuration(millis: String?): String {
        val value = millis?.toIntOrNull() ?: return "00:00"
        return SimpleDateFormat("mm:ss", Locale.getDefault()).format(value)
    }

    private fun formatYear(date: String?): String =
        runCatching {
            LocalDateTime.parse(date, DateTimeFormatter.ISO_DATE_TIME).year.toString()
        }.getOrDefault("")

    private fun observeViewModel() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            binding.playButton.isEnabled = state.isPlayButtonEnabled
            binding.playButton.setImageResource(
                if (state.isPlaying) R.drawable.ic_pause_button_100
                else R.drawable.ic_play_button_100
            )
            binding.currentTrackPlayTime.text = state.position
            binding.trackFavButton.setImageResource(
                if (state.isFavourite) R.drawable.ic_fav_button_active_51
                else R.drawable.ic_fav_button_51
            )
        }
        viewModel.playlists.observe(viewLifecycleOwner) { playlists ->
            playlistsAdapter.update(playlists)
        }
        viewModel.addToPlaylistResult.observe(viewLifecycleOwner) { result ->
            val message = if (result.isAdded) {
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                getString(R.string.track_added_to_playlist, result.playlistName)
            } else {
                getString(R.string.track_already_in_playlist, result.playlistName)
            }
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.pause()
    }

    override fun onDestroyView() {
        binding.playlistsRecyclerView.adapter = null
        super.onDestroyView()
    }
}