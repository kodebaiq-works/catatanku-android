package id.catatanku.app.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import id.catatanku.app.model.SortOrder

class NotePreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isGridView: Boolean
        get() = prefs.getBoolean(KEY_GRID_VIEW, true)
        set(value) = prefs.edit().putBoolean(KEY_GRID_VIEW, value).apply()

    var sortOrder: SortOrder
        get() = SortOrder.fromKey(prefs.getString(KEY_SORT_ORDER, SortOrder.UPDATED_DESC.key))
        set(value) = prefs.edit().putString(KEY_SORT_ORDER, value.key).apply()

    var themeMode: Int
        get() = prefs.getInt(KEY_THEME_MODE, THEME_SYSTEM)
        set(value) {
            prefs.edit().putInt(KEY_THEME_MODE, value).apply()
            applyThemeMode()
        }

    fun applyThemeMode() {
        val delegateMode = when (themeMode) {
            THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(delegateMode)
    }

    fun themeLabel(): String = when (themeMode) {
        THEME_LIGHT -> "Terang"
        THEME_DARK -> "Gelap"
        else -> "Sistem"
    }

    companion object {
        private const val PREFS_NAME = "catatanku_prefs"
        private const val KEY_GRID_VIEW = "grid_view"
        private const val KEY_SORT_ORDER = "sort_order"
        private const val KEY_THEME_MODE = "theme_mode"

        const val THEME_SYSTEM = 0
        const val THEME_LIGHT = 1
        const val THEME_DARK = 2
    }
}
