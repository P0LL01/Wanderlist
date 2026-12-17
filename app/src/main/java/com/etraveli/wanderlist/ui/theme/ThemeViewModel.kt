package com.etraveli.wanderlist.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.etraveli.wanderlist.WanderlistApplication
import com.etraveli.wanderlist.data.local.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Holds the theme the user picked, for the whole app. */
class ThemeViewModel(private val settingsStore: SettingsStore) : ViewModel() {

    // null = the user has not picked yet, so the app follows the phone's setting
    private val _darkTheme = MutableStateFlow<Boolean?>(null)
    val darkTheme: StateFlow<Boolean?> = _darkTheme.asStateFlow()

    init {
        viewModelScope.launch {
            settingsStore.darkTheme.collect { saved -> _darkTheme.value = saved }
        }
    }

    fun onDarkThemeChange(dark: Boolean) {
        viewModelScope.launch { settingsStore.setDarkTheme(dark) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as WanderlistApplication).container
                ThemeViewModel(container.settingsStore)
            }
        }
    }
}
