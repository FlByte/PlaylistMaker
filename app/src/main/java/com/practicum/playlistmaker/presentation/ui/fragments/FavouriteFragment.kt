package com.practicum.playlistmaker.presentation.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.practicum.playlistmaker.databinding.FavouriteFragmentBinding
import org.koin.androidx.viewmodel.ext.android.viewModel
import kotlin.getValue

class FavouriteFragment: Fragment() {
    companion object {
        fun newInstance() = FavouriteFragment().apply {  }
    }
    private lateinit var binding: FavouriteFragmentBinding
    private val favouriteViewModel: FavouriteViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FavouriteFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        favouriteViewModel.observeState().observe(viewLifecycleOwner) { render(it) }
    }

    private fun render(state: FavouriteUiState) {
        when(state) {
            FavouriteUiState.Empty -> {
                binding.apply {
                    errorText.visibility = View.VISIBLE
                    errorImage.visibility = View.VISIBLE
                }
            }
        }
    }
}