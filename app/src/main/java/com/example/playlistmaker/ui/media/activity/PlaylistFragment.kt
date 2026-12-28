package com.example.playlistmaker.ui.media.activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.PlaylistFragmentBinding
import com.example.playlistmaker.ui.media.view_model.PlaylistState
import com.example.playlistmaker.ui.media.view_model.PlaylistViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class PlaylistFragment : Fragment() {
    private val viewModel: PlaylistViewModel by viewModel()
    private lateinit var adapter: PlaylistAdapter

    companion object {
        private const val COLUMN_COUNT = 2

        fun newInstance() = PlaylistFragment()
    }

    private var _binding: PlaylistFragmentBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PlaylistFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PlaylistAdapter(emptyList())
        binding.playlistRecyclerView.layoutManager =
            GridLayoutManager(requireContext(), COLUMN_COUNT)
        binding.playlistRecyclerView.adapter = adapter

        binding.newPlaylist.setOnClickListener {
            findNavController().navigate(R.id.action_mediaFragment_to_newPlaylistFragment)
        }

        viewModel.state.observe(viewLifecycleOwner) { state -> render(state) }
    }

    private fun render(state: PlaylistState) {
        val hasContent = state is PlaylistState.Content
        if (state is PlaylistState.Content) {
            adapter.update(state.playlists)
        }

        binding.playlistRecyclerView.isVisible = hasContent
        binding.favPlaceholderImg.isVisible = !hasContent
        binding.favPlaceholderText.isVisible = !hasContent
    }

    override fun onDestroyView() {
        binding.playlistRecyclerView.adapter = null
        super.onDestroyView()
        _binding = null
    }
}