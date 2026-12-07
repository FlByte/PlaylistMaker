package com.practicum.playlistmaker.presentation.ui.fragments

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

sealed interface FavouriteUiState {
    data object Empty: FavouriteUiState
}

class FavouriteViewModel(): ViewModel() {
    private val state = MutableLiveData<FavouriteUiState>()
    fun observeState(): LiveData<FavouriteUiState> = state

    init {
        state.postValue(FavouriteUiState.Empty)
    }
}