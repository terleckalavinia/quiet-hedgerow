package com.Harfuzu5.Begrab.presentation.settings

import androidx.lifecycle.ViewModel
import com.Harfuzu5.Begrab.domain.model.AppSettings
import com.Harfuzu5.Begrab.domain.repository.ProgressRepository
import com.Harfuzu5.Begrab.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val confirmVisible: Boolean = false,
    val clearedAt: Int = 0
)

class SettingsViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val state = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val stored = settings.load()
        state.update { it.copy(settings = stored) }
    }

    fun toggleShadePreview() {
        val updated = settings.setShadePreview(!state.value.settings.shadePreview)
        state.update { it.copy(settings = updated) }
    }

    fun toggleShadeTexture() {
        val updated = settings.setShadeTexture(!state.value.settings.shadeTexture)
        state.update { it.copy(settings = updated) }
    }

    fun toggleCoachHints() {
        val updated = settings.setCoachHints(!state.value.settings.coachHints)
        state.update { it.copy(settings = updated) }
    }

    fun armCoach() {
        val updated = settings.setCoachHints(true)
        state.update { it.copy(settings = updated) }
    }

    fun askReset() {
        state.update { it.copy(confirmVisible = true) }
    }

    fun cancelReset() {
        state.update { it.copy(confirmVisible = false) }
    }

    fun confirmReset() {
        progress.clear()
        state.update { it.copy(confirmVisible = false, clearedAt = it.clearedAt + 1) }
    }
}
