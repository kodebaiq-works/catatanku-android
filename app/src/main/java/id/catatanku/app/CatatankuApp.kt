package id.catatanku.app

import android.app.Application
import id.catatanku.app.data.NotePreferences

class CatatankuApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotePreferences(this).applyThemeMode()
    }
}
