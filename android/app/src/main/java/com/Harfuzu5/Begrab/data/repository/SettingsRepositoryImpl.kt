package com.Harfuzu5.Begrab.data.repository

import com.Harfuzu5.Begrab.data.local.PreferencesStore
import com.Harfuzu5.Begrab.domain.model.AppSettings
import com.Harfuzu5.Begrab.domain.repository.SettingsRepository

class SettingsRepositoryImpl(private val store: PreferencesStore) : SettingsRepository {

    override fun load(): AppSettings = AppSettings(
        shadePreview = store.readBoolean(KEY_PREVIEW, true),
        shadeTexture = store.readBoolean(KEY_TEXTURE, false),
        coachHints = store.readBoolean(KEY_COACH, true),
        tutorialSeen = store.readBoolean(KEY_SEEN, false)
    )

    override fun setShadePreview(enabled: Boolean): AppSettings {
        store.writeBoolean(KEY_PREVIEW, enabled)
        return load()
    }

    override fun setShadeTexture(enabled: Boolean): AppSettings {
        store.writeBoolean(KEY_TEXTURE, enabled)
        return load()
    }

    override fun setCoachHints(enabled: Boolean): AppSettings {
        store.writeBoolean(KEY_COACH, enabled)
        if (enabled) store.writeBoolean(KEY_SEEN, false)
        return load()
    }

    override fun markTutorialSeen(): AppSettings {
        store.writeBoolean(KEY_SEEN, true)
        return load()
    }

    private companion object {
        const val KEY_PREVIEW = "setting_shade_preview"
        const val KEY_TEXTURE = "setting_shade_texture"
        const val KEY_COACH = "setting_coach_hints"
        const val KEY_SEEN = "setting_tutorial_seen"
    }
}
