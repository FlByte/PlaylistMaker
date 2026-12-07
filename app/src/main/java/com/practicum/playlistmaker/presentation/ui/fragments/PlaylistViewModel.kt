package com.practicum.playlistmaker.presentation.ui.fragments

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

sealed interface PlaylistUiState{
    data object Empty: PlaylistUiState
}

class PlaylistViewModel(): ViewModel() {
    private val state = MutableLiveData<PlaylistUiState>()
    fun observeState(): LiveData<PlaylistUiState> = state

    init {
        state.postValue(PlaylistUiState.Empty)
    }
}