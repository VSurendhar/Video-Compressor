package com.voiddeveleopers.videocompressor.feature.settings.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.voiddeveleopers.videocompressor.feature.settings.domain.SettingsRepository
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.SettingsAction
import com.voiddeveleopers.videocompressor.feature.settings.presentation.components.SettingsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState(repository.settings.value))
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.settings.collect { settings -> _state.update { it.copy(settings = settings) } }
        }
    }

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.OnCodecPick -> repository.update { it.copy(codec = action.codec) }
            is SettingsAction.OnKeepDateChange -> repository.update { it.copy(keepDateAndLocation = action.on) }
            is SettingsAction.OnNotifyChange -> repository.update { it.copy(notifyWhenDone = action.on) }
            is SettingsAction.OnNotificationCheck ->
                _state.update { it.copy(notificationsAllowed = action.allowed) }
            is SettingsAction.OnSaveFolderPick -> repository.setSaveFolder(action.uri)
        }
    }
}
