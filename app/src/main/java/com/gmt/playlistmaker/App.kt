package com.gmt.playlistmaker

import android.app.Application
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

class App: Application() {
    var darkTheme = false
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate() {
        super.onCreate()
        sharedPreferences = getSharedPreferences(MAIN_SHARED, MODE_PRIVATE)
        darkTheme = sharedPreferences.getBoolean(KEY_FOR_CHECKED, false)
        switchTheme(darkTheme)
    }

    fun switchTheme(darkThemeEnabled: Boolean) {
        sharedPreferences.edit { putBoolean(KEY_FOR_CHECKED, darkThemeEnabled) }

        darkTheme = darkThemeEnabled

        AppCompatDelegate.setDefaultNightMode(
            if (darkThemeEnabled) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
        )
    }
    companion object{
        const val MAIN_SHARED = "main_shared"
        const val KEY_FOR_CHECKED = "key_for_checked"
    }
}