package com.Harfuzu5.Begrab.core.di

import android.content.Context
import com.Harfuzu5.Begrab.data.local.PreferencesStore
import com.Harfuzu5.Begrab.data.repository.ProgressRepositoryImpl
import com.Harfuzu5.Begrab.data.repository.SettingsRepositoryImpl

object ServiceLocator {

    private var factory: AppViewModelFactory? = null

    fun init(context: Context) {
        if (factory == null) {
            val store = PreferencesStore(context.applicationContext)
            factory = AppViewModelFactory(
                progress = ProgressRepositoryImpl(store),
                settings = SettingsRepositoryImpl(store)
            )
        }
    }

    val viewModelFactory: AppViewModelFactory
        get() = checkNotNull(factory)
}
