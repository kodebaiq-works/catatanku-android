package id.catatanku.app.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import id.catatanku.app.model.ChecklistItem
import id.catatanku.app.model.Note
import id.catatanku.app.model.NoteColor
import id.catatanku.app.model.NoteStatus
import id.catatanku.app.model.SortOrder
import org.json.JSONArray
import org.json.JSONObject

class NoteDatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.enableWriteAheadLogging()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_NOTES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL DEFAULT '',
                $COL_CONTENT TEXT NOT NULL DEFAULT '',
                $COL_IS_CHECKLIST INTEGER NOT NULL DEFAULT 0,
                $COL_CHECKLIST_JSON TEXT NOT NULL DEFAULT '[]',
                $COL_CATEGORY TEXT NOT NULL DEFAULT 'Umum',
                $COL_COLOR_KEY TEXT NOT NULL DEFAULT 'default',
                $COL_IS_PINNED INTEGER NOT NULL DEFAULT 0,
                $COL_STATUS TEXT NOT NULL DEFAULT 'active',
                $COL_CREATED_AT INTEGER NOT NULL,
                $COL_UPDATED_AT INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_notes_status ON $TABLE_NOTES($COL_STATUS)")
        db.execSQL("CREATE INDEX idx_notes_updated ON $TABLE_NOTES($COL_UPDATED_AT)")
        seedStarterNotes(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Placeholder for future schema migrations
    }

    private fun seedStarterNotes(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        val welcome = Note(
            title = "Selamat datang di Catatanku!",
            content = "Semua catatan tersimpan aman secara offline di perangkat Anda.\n\nTips cepat:\n• Ketuk & tahan kartu catatan untuk menu cepat (Sematkan, Duplikat, Arsip, Bagikan, Hapus).\n• Gunakan tombol Checklist di editor untuk daftar belanja atau to-do harian.\n• Buka menu ≡ untuk Mode Gelap, Arsip, Sampah, dan Backup JSON.",
            isChecklist = false,
            category = "Umum",
            colorKey = NoteColor.SKY.key,
            isPinned = true,
            status = NoteStatus.ACTIVE,
            createdAt = now - 300_000,
            updatedAt = now - 60_000
        )
        val checklistItems = listOf(
            ChecklistItem("Coba centang item ini", true),
            ChecklistItem("Tambahkan catatan pertama milikmu", false),
            ChecklistItem("Pilih warna kartu favoritmu", false),
            ChecklistItem("Coba mode gelap di ikon bulan", false)
        )
        val todo = Note(
            title = "Daftar Mulai Cepat",
            content = "",
            isChecklist = true,
            checklistJson = ChecklistItem.listToJsonString(checklistItems),
            category = "Belajar",
            colorKey = NoteColor.MINT.key,
            isPinned = false,
            status = NoteStatus.ACTIVE,
            createdAt = now - 240_000,
            updatedAt = now - 120_000
        )
        val idea = Note(
            title = "Ide Proyek Akhir Pekan",
            content = "1. Rapikan meja kerja & kabel charger\n2. Baca 20 halaman buku favorit\n3. Catat ide bisnis atau konten baru di sini\n4. Backup catatan ke file JSON setiap akhir bulan",
            isChecklist = false,
            category = "Ide",
            colorKey = NoteColor.CREAM.key,
            isPinned = false,
            status = NoteStatus.ACTIVE,
            createdAt = now - 180_000,
            updatedAt = now - 180_000
        )
        listOf(welcome, todo, idea).forEach { note ->
            db.insert(TABLE_NOTES, null, note.toContentValues())
        }
    }

    fun getNotes(
        status: NoteStatus,
        category: String = "Semua",
        query: String = "",
        sortOrder: SortOrder = SortOrder.UPDATED_DESC
    ): List<Note> {
        val db = readableDatabase
        val selectionParts = mutableListOf("$COL_STATUS = ?")
        val selectionArgs = mutableListOf(status.dbValue)

        if (category != "Semua" && status == NoteStatus.ACTIVE) {
            selectionParts.add("$COL_CATEGORY = ?")
            selectionArgs.add(category)
        }

        val orderClause = when (sortOrder) {
            SortOrder.UPDATED_DESC -> "$COL_IS_PINNED DESC, $COL_UPDATED_AT DESC"
            SortOrder.CREATED_DESC -> "$COL_IS_PINNED DESC, $COL_CREATED_AT DESC"
            SortOrder.TITLE_ASC -> "$COL_IS_PINNED DESC, CASE WHEN TRIM($COL_TITLE) = '' THEN 1 ELSE 0 END ASC, LOWER($COL_TITLE) ASC, $COL_UPDATED_AT DESC"
            SortOrder.COLOR -> "$COL_IS_PINNED DESC, $COL_COLOR_KEY ASC, $COL_UPDATED_AT DESC"
        }

        val rawList = mutableListOf<Note>()
        db.query(
            TABLE_NOTES,
            null,
            selectionParts.joinToString(" AND "),
            selectionArgs.toTypedArray(),
            null,
            null,
            orderClause
        ).use { cursor ->
            while (cursor.moveToNext()) {
                rawList.add(cursor.toNote())
            }
        }

        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return rawList

        return rawList.filter { note ->
            note.title.lowercase().contains(trimmed) ||
                note.content.lowercase().contains(trimmed) ||
                note.category.lowercase().contains(trimmed) ||
                note.checklistItems().any { it.text.lowercase().contains(trimmed) }
        }
    }

    fun getAllNotesForBackup(): List<Note> {
        val db = readableDatabase
        val list = mutableListOf<Note>()
        db.query(TABLE_NOTES, null, null, null, null, null, "$COL_UPDATED_AT DESC").use { cursor ->
            while (cursor.moveToNext()) {
                list.add(cursor.toNote())
            }
        }
        return list
    }

    fun getNoteById(id: Long): Note? {
        if (id <= 0L) return null
        val db = readableDatabase
        db.query(
            TABLE_NOTES,
            null,
            "$COL_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.toNote() else null
        }
    }

    fun countByStatus(status: NoteStatus): Int {
        val db = readableDatabase
        db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_NOTES WHERE $COL_STATUS = ?",
            arrayOf(status.dbValue)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    fun insertNote(note: Note): Long {
        val db = writableDatabase
        return db.insert(TABLE_NOTES, null, note.toContentValues())
    }

    fun updateNote(note: Note): Int {
        val db = writableDatabase
        return db.update(
            TABLE_NOTES,
            note.toContentValues(),
            "$COL_ID = ?",
            arrayOf(note.id.toString())
        )
    }

    fun setPinned(id: Long, pinned: Boolean) {
        val values = ContentValues().apply {
            put(COL_IS_PINNED, if (pinned) 1 else 0)
            put(COL_UPDATED_AT, System.currentTimeMillis())
        }
        writableDatabase.update(TABLE_NOTES, values, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun setStatus(id: Long, status: NoteStatus) {
        val values = ContentValues().apply {
            put(COL_STATUS, status.dbValue)
            if (status != NoteStatus.ACTIVE) {
                put(COL_IS_PINNED, 0)
            }
            put(COL_UPDATED_AT, System.currentTimeMillis())
        }
        writableDatabase.update(TABLE_NOTES, values, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun duplicateNote(source: Note): Long {
        val now = System.currentTimeMillis()
        val copyTitle = if (source.title.isNotBlank()) "${source.title} (Salinan)" else ""
        val copy = source.copy(
            id = 0L,
            title = copyTitle,
            isPinned = false,
            status = NoteStatus.ACTIVE,
            createdAt = now,
            updatedAt = now
        )
        return insertNote(copy)
    }

    fun deletePermanently(id: Long) {
        writableDatabase.delete(TABLE_NOTES, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun emptyTrash(): Int {
        return writableDatabase.delete(
            TABLE_NOTES,
            "$COL_STATUS = ?",
            arrayOf(NoteStatus.TRASH.dbValue)
        )
    }

    fun exportBackupJsonString(): String {
        val notes = getAllNotesForBackup()
        val notesArray = JSONArray()
        notes.forEach { notesArray.put(it.toBackupJson()) }
        val root = JSONObject().apply {
            put("app", "Catatanku")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("notes", notesArray)
        }
        return root.toString(2)
    }

    fun importBackupJsonString(rawJson: String): Int {
        val root = JSONObject(rawJson)
        val array = root.getJSONArray("notes")
        val db = writableDatabase
        var imported = 0
        db.beginTransaction()
        try {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val note = Note.fromBackupJson(obj)
                if (!note.isEmptyContent()) {
                    val rowId = db.insert(TABLE_NOTES, null, note.toContentValues())
                    if (rowId != -1L) imported++
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return imported
    }

    private fun Note.toContentValues(): ContentValues = ContentValues().apply {
        put(COL_TITLE, title)
        put(COL_CONTENT, content)
        put(COL_IS_CHECKLIST, if (isChecklist) 1 else 0)
        put(COL_CHECKLIST_JSON, checklistJson)
        put(COL_CATEGORY, category)
        put(COL_COLOR_KEY, colorKey)
        put(COL_IS_PINNED, if (isPinned) 1 else 0)
        put(COL_STATUS, status.dbValue)
        put(COL_CREATED_AT, createdAt)
        put(COL_UPDATED_AT, updatedAt)
    }

    private fun Cursor.toNote(): Note {
        return Note(
            id = getLong(getColumnIndexOrThrow(COL_ID)),
            title = getString(getColumnIndexOrThrow(COL_TITLE)),
            content = getString(getColumnIndexOrThrow(COL_CONTENT)),
            isChecklist = getInt(getColumnIndexOrThrow(COL_IS_CHECKLIST)) == 1,
            checklistJson = getString(getColumnIndexOrThrow(COL_CHECKLIST_JSON)),
            category = getString(getColumnIndexOrThrow(COL_CATEGORY)),
            colorKey = getString(getColumnIndexOrThrow(COL_COLOR_KEY)),
            isPinned = getInt(getColumnIndexOrThrow(COL_IS_PINNED)) == 1,
            status = NoteStatus.fromDb(getString(getColumnIndexOrThrow(COL_STATUS))),
            createdAt = getLong(getColumnIndexOrThrow(COL_CREATED_AT)),
            updatedAt = getLong(getColumnIndexOrThrow(COL_UPDATED_AT))
        )
    }

    companion object {
        private const val DATABASE_NAME = "catatanku.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NOTES = "notes"

        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_CONTENT = "content"
        private const val COL_IS_CHECKLIST = "is_checklist"
        private const val COL_CHECKLIST_JSON = "checklist_json"
        private const val COL_CATEGORY = "category"
        private const val COL_COLOR_KEY = "color_key"
        private const val COL_IS_PINNED = "is_pinned"
        private const val COL_STATUS = "status"
        private const val COL_CREATED_AT = "created_at"
        private const val COL_UPDATED_AT = "updated_at"

        @Volatile
        private var instance: NoteDatabaseHelper? = null

        fun getInstance(context: Context): NoteDatabaseHelper {
            return instance ?: synchronized(this) {
                instance ?: NoteDatabaseHelper(context).also { instance = it }
            }
        }
    }
}
