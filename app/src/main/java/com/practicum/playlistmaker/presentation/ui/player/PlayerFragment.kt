package com.practicum.playlistmaker.presentation.ui.player

import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.databinding.PlayerFragmentBinding
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf


class PlayerFragment: Fragment() {
    companion object {
        private const val ARGS_TRACK_KEY = "track_id"

        fun createArgs(trackId: Long): Bundle = Bundle().apply {
            putLong(ARGS_TRACK_KEY, trackId)
        }
    }
    private var _binding: PlayerFragmentBinding? = null
    private val binding get() = _binding!!
    private val playerViewModel: PlayerViewModel by viewModel{
        parametersOf(requireArguments().getLong(ARGS_TRACK_KEY))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PlayerFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.playerBackButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.playerPlayButton.setOnClickListener {
            playerViewModel.onPlayButtonClicked()
        }
        playerViewModel.observePlayerState().observe(viewLifecycleOwner) {
            render(it)
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    override fun onPause() {
        playerViewModel.pausePlayer()
        super.onPause()
    }

    private fun render(state: PlayerUiState) {
        if (state !is PlayerUiState.Content) return
        val track = state.track

        binding.apply {
            playerTrackName.text = track?.trackName
            playerArtistName.text = track?.artistName
            musicDuration.text = state.formattedTime
            timer.text = state.positionText
            playerPlayButton.isEnabled = state.isPlayEnabled
            playerPlayButton.setBackgroundResource(
                if (state.isPlaying) R.drawable.stop else R.drawable.play
            )
        }

        Glide.with(requireView())
            .load(track?.artworkUrl512)
            .placeholder(R.drawable.music_placeholder)
            .centerCrop()
            .transform(RoundedCorners(
                TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    2f,
                    resources.displayMetrics
                ).toInt()
            ))
            .into(binding.playerAlbumImg)

        binding.albumNameGroup.visibility = View.GONE
        track?.collectionName?.let {
            binding.albumName.text = it
            binding.albumNameGroup.visibility = View.VISIBLE
        }
        binding.yearGroup.visibility = View.GONE
        track?.releaseYear?.let {
            binding.musicYear.text = it
            binding.yearGroup.visibility = View.VISIBLE
        }
        binding.genreGroup.visibility = View.GONE
        track?.primaryGenreName?.let {
            binding.musicGenre.text = it
            binding.genreGroup.visibility = View.VISIBLE
        }
        binding.countryGroup.visibility = View.GONE
        track?.country?.let {
            binding.musicCountry.text = it
            binding.countryGroup.visibility = View.VISIBLE
        }
    }

}