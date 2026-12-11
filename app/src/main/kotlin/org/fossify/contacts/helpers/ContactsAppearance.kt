package org.fossify.contacts.helpers

enum class ContactsThemeMode {
    System, Dark, Light;

    fun isDark(systemDark: Boolean): Boolean = when (this) {
        System -> systemDark
        Dark -> true
        Light -> false
    }
}

enum class ContactsPalette {
    System, Indigo, Teal, Violet, Plum,
}

data class ContactsAppearance(
    val mode: ContactsThemeMode = ContactsThemeMode.System,
    val palette: ContactsPalette = ContactsPalette.System,
)
