package org.fossify.contacts.helpers

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.fossify.commons.helpers.BaseConfig
import org.fossify.commons.helpers.SHOW_TABS

class Config(context: Context) : BaseConfig(context) {
    companion object {
        private const val APPEARANCE_PREFS = "contacts_appearance"
        private const val THEME_MODE = "theme_mode"
        private const val COLOR_PALETTE = "color_palette"

        fun newInstance(context: Context) = Config(context)
    }

    private val appearancePrefs by lazy {
        context.getSharedPreferences(APPEARANCE_PREFS, Context.MODE_PRIVATE)
    }

    var themeMode: ContactsThemeMode
        get() = appearancePrefs.getString(THEME_MODE, null).let { stored ->
            ContactsThemeMode.entries.firstOrNull { it.name == stored } ?: ContactsThemeMode.System
        }
        set(mode) = appearancePrefs.edit { putString(THEME_MODE, mode.name) }

    var colorPalette: ContactsPalette
        get() = appearancePrefs.getString(COLOR_PALETTE, null).let { stored ->
            ContactsPalette.entries.firstOrNull { it.name == stored } ?: ContactsPalette.System
        }
        set(palette) = appearancePrefs.edit { putString(COLOR_PALETTE, palette.name) }

    val appearance: ContactsAppearance
        get() = ContactsAppearance(themeMode, colorPalette)

    fun observeAppearance(onChange: (ContactsAppearance) -> Unit): () -> Unit {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            onChange(appearance)
        }
        appearancePrefs.registerOnSharedPreferenceChangeListener(listener)
        onChange(appearance)
        return { appearancePrefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    var showTabs: Int
        get() = prefs.getInt(SHOW_TABS, ALL_TABS_MASK)
        set(showTabs) = prefs.edit().putInt(SHOW_TABS, showTabs).apply()

    var autoBackupContactSources: Set<String>
        get() = prefs.getStringSet(AUTO_BACKUP_CONTACT_SOURCES, setOf())!!
        set(autoBackupContactSources) = prefs.edit().remove(AUTO_BACKUP_CONTACT_SOURCES).putStringSet(AUTO_BACKUP_CONTACT_SOURCES, autoBackupContactSources)
            .apply()
}
