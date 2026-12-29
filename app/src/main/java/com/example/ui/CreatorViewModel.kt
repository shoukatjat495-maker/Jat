package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChannelSnapshot
import com.example.data.ThemePreferences
import com.example.data.VideosUiState
import com.example.data.YouTubeFeedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CreatorViewModel(application: Application) : AndroidViewModel(application) {

    private val feedRepository = YouTubeFeedRepository()
    private val themePreferences = ThemePreferences(application.applicationContext)

    val isDarkTheme: StateFlow<Boolean> = themePreferences.isDarkTheme
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = true
        )

    private val _videosState = MutableStateFlow<VideosUiState>(VideosUiState.Loading)
    val videosState: StateFlow<VideosUiState> = _videosState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var lastSnapshot: ChannelSnapshot? = null

    init {
        refreshChannelFeed()
    }

    fun toggleTheme() {
        viewModelScope.launch {
            themePreferences.setDarkTheme(!isDarkTheme.value)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            themePreferences.setDarkTheme(enabled)
        }
    }

    fun refreshChannelFeed() {
        viewModelScope.launch {
            if (lastSnapshot == null) {
                _videosState.value = VideosUiState.Loading
            }
            _isRefreshing.value = true

            val result = feedRepository.fetchLiveChannelSnapshot()
            result.fold(
                onSuccess = { snapshot ->
                    lastSnapshot = snapshot
                    _videosState.value = VideosUiState.Success(snapshot)
                },
                onFailure = { error ->
                    val fallbackMsg = error.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Unable to reach YouTube right now. Please check your connection."
                    _videosState.value = VideosUiState.Error(
                        message = fallbackMsg,
                        cachedSnapshot = lastSnapshot
                    )
                }
            )
            _isRefreshing.value = false
        }
    }
}
