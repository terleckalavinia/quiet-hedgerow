package com.Harfuzu5.Begrab.domain.repository

import com.Harfuzu5.Begrab.domain.model.AppSettings

interface SettingsRepository {

    fun load(): AppSettings

    fun setShadePreview(enabled: Boolean): AppSettings

    fun setShadeTexture(enabled: Boolean): AppSettings

    fun setCoachHints(enabled: Boolean): AppSettings

    fun markTutorialSeen(): AppSettings
}
