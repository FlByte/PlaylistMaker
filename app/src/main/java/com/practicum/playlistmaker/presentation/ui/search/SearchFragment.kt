package com.practicum.playlistmaker.presentation.ui.search

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.Fragment
import androidx.core.widget.doOnTextChanged
import androidx.navigation.fragment.findNavController
import com.practicum.playlistmaker.databinding.SearchFragmentBinding
import com.practicum.playlistmaker.presentation.util.ClickDebouncer
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.presentation.ui.player.PlayerFragment
import kotlin.collections.emptyList

class SearchFragment: Fragment() {

    private var _binding: SearchFragmentBinding? = null
    private val binding get() = _binding!!
    private val searchViewModel: SearchViewModel by viewModel()
    private val clickDebouncer: ClickDebouncer by inject()
    private lateinit var searchAdapter: MusicAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = SearchFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (savedInstanceState == null) {
            binding.searchEditFrame.clearFocus()
            searchViewModel.onScreenStarted()
        }

        searchAdapter = MusicAdapter(emptyList())
        binding.musicRecyclerView.adapter = searchAdapter
        binding.clearTextButton.setOnClickListener { view ->
            (requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
                ?.hideSoftInputFromWindow(view.windowToken, 0)
            searchViewModel.onClearClicked()
        }

        binding.reloadButton.setOnClickListener {
            if (clickDebouncer.clickDebounce()) searchViewModel.onReloadClicked()
        }

        binding.clearHistoryButton.setOnClickListener {
            if (clickDebouncer.clickDebounce()) searchViewModel.onClearHistoryClicked()
        }

        var isProgramChange = false

        binding.searchEditFrame.doOnTextChanged { text, _, _, _ ->
            _binding?.let {
                it.clearTextButton.visibility = if (text.isNullOrEmpty()) View.GONE else View.VISIBLE
            }
            if (!isProgramChange) {
                searchViewModel.onQueryChanged(text?.toString().orEmpty())
            }
        }

        binding.searchEditFrame.setOnFocusChangeListener { _, hasFocus ->
            searchViewModel.onFocusChanged(hasFocus)
        }

        searchAdapter.setOnItemClickListener { track ->
            if (clickDebouncer.clickDebounce()) {
                val trackId = searchViewModel.onTrackClicked(track)
                findNavController().navigate(
                    R.id.action_searchFragment_to_playerFragment,
                    PlayerFragment.createArgs(trackId)
                )
            }
        }

        searchViewModel.observeQuery().observe(viewLifecycleOwner) { query ->
            if (binding.searchEditFrame.text.toString() != query) {
                isProgramChange = true
                binding.searchEditFrame.setText(query)
                isProgramChange = false
            }

        }

        searchViewModel.observeState().observe(viewLifecycleOwner) { render(it) }
    }

    override fun onDestroyView() {
        clickDebouncer.clear()
        _binding = null
        super.onDestroyView()
    }

    private fun render(state: SearchUiState) {
        hideMessage()
        binding.progressBar.visibility = View.GONE

        when (state) {
            is SearchUiState.History -> {
                searchAdapter.submit(state.tracks)
                binding.apply {
                    historyText.visibility = View.VISIBLE
                    clearHistoryButton.visibility = View.VISIBLE
                    musicRecyclerView.visibility = View.VISIBLE
                }
            }
            is SearchUiState.Tracks -> {
                searchAdapter.submit(state.tracks)
                binding.musicRecyclerView.visibility = View.VISIBLE
            }
            is SearchUiState.Loading -> binding.progressBar.visibility = View.VISIBLE
            is SearchUiState.Error -> showMessage(getString(R.string.ethernet_error), true)
            is SearchUiState.Empty -> showMessage(getString(R.string.nothing_found), false)
            is SearchUiState.MaxQueryLength -> showMessage(getString(R.string.to_long_query), false)
            is SearchUiState.Idle -> Unit
        }
    }

    private fun showMessage(text: String, ethernetError: Boolean) {
        binding.apply {
            musicRecyclerView.visibility = View.GONE
            progressBar.visibility = View.GONE
            errorText.visibility = View.VISIBLE
            errorImage.visibility = View.VISIBLE
            clearHistoryButton.visibility = View.GONE
            historyText.visibility = View.GONE
            errorText.text = text
        }
        searchAdapter.submit(emptyList())

        if (ethernetError) {
            binding.reloadButton.visibility = View.VISIBLE
            binding.errorImage.setImageResource(R.drawable.ethernet_error)
        } else {
            binding.reloadButton.visibility = View.GONE
            binding.errorImage.setImageResource(R.drawable.nothing_found)
        }
    }

    private fun hideMessage() {
        binding.errorText.visibility = View.GONE
        binding.errorImage.visibility = View.GONE
        binding.reloadButton.visibility = View.GONE
        binding.clearHistoryButton.visibility = View.GONE
        binding.historyText.visibility = View.GONE
        binding.musicRecyclerView.visibility = View.GONE
    }
}