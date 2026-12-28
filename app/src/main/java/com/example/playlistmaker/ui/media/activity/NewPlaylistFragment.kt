package com.example.playlistmaker.ui.media.activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.PlaylistFragmentNewBinding
import com.example.playlistmaker.ui.media.view_model.NewPlaylistViewModel
import com.example.playlistmaker.utils.Utilities
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.koin.androidx.viewmodel.ext.android.viewModel

class NewPlaylistFragment : Fragment() {
    private var _binding: PlaylistFragmentNewBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NewPlaylistViewModel by viewModel()

    private val pickCover = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let(viewModel::onCoverSelected)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PlaylistFragmentNewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.playlistCover.setOnClickListener {
            pickCover.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        binding.playlistBackArrow.setOnClickListener { closeScreen() }
        binding.playlistCreateButton.setOnClickListener {
            viewModel.createPlaylist(
                binding.playlistNameEditText.text.toString(),
                binding.playlistDescriptionEditText.text.toString()
            )
        }
        binding.playlistNameEditText.doAfterTextChanged { text ->
            binding.playlistCreateButton.isEnabled = !text.isNullOrBlank()
        }

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    closeScreen()
                }
            }
        )

        viewModel.coverUri.observe(viewLifecycleOwner) { uri ->
            binding.playlistCover.background = null
            Glide.with(binding.playlistCover)
                .load(uri)
                .transform(
                    CenterCrop(),
                    RoundedCorners(Utilities.dpToPx(8f, binding.playlistCover.context))
                )
                .into(binding.playlistCover)
        }
        viewModel.playlistCreated.observe(viewLifecycleOwner) { name ->
            Toast.makeText(
                requireContext(),
                getString(R.string.playlist_created, name),
                Toast.LENGTH_SHORT
            ).show()
            findNavController().navigateUp()
        }
        viewModel.creationError.observe(viewLifecycleOwner) {
            Toast.makeText(
                requireContext(),
                R.string.playlist_creation_error,
                Toast.LENGTH_SHORT
            ).show()
        }

        applyBottomInset()
    }

    private fun applyBottomInset() {
        val scrollView = binding.playlistContentScroll
        val initialPaddingLeft = scrollView.paddingLeft
        val initialPaddingTop = scrollView.paddingTop
        val initialPaddingRight = scrollView.paddingRight
        val initialPaddingBottom = scrollView.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(scrollView) { view, insets ->
            val bottomInset = insets.getInsets(
                WindowInsetsCompat.Type.ime() or WindowInsetsCompat.Type.systemBars()
            ).bottom
            view.setPadding(
                initialPaddingLeft,
                initialPaddingTop,
                initialPaddingRight,
                initialPaddingBottom + bottomInset
            )
            insets
        }
        ViewCompat.requestApplyInsets(scrollView)
    }

    private fun closeScreen() {
        val hasUnsavedData = viewModel.coverUri.value != null ||
            !binding.playlistNameEditText.text.isNullOrEmpty() ||
            !binding.playlistDescriptionEditText.text.isNullOrEmpty()

        if (!hasUnsavedData) {
            findNavController().navigateUp()
            return
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.finish_playlist_creation_title)
            .setMessage(R.string.finish_playlist_creation_message)
            .setNegativeButton(R.string.playlist_creation_cancel, null)
            .setPositiveButton(R.string.playlist_creation_finish) { _, _ ->
                findNavController().navigateUp()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
