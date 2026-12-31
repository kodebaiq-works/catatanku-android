package id.catatanku.app.model

import androidx.annotation.ColorRes
import id.catatanku.app.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

enum class NoteStatus(val dbValue: String) {
    ACTIVE("active"),
    ARCHIVED("archived"),
    TRASH("trash");

    companion object {
        fun fromDb(value: String?): NoteStatus {
            return entries.firstOrNull { it.dbValue == value } ?: ACTIVE
        }
    }
}

enum class NoteColor(
    val key: String,
    val label: String,
    @ColorRes val bgColorRes: Int,
    @ColorRes val strokeColorRes: Int
) {
    DEFAULT("default", "Putih", R.color.note_default, R.color.note_stroke_default),
    CREAM("cream", "Krem", R.color.note_cream, R.color.note_stroke_cream),
    MINT("mint", "Mint", R.color.note_mint, R.color.note_stroke_mint),
    SKY("sky", "Biru", R.color.note_sky, R.color.note_stroke_sky),
    LAVENDER("lavender", "Ungu", R.color.note_lavender, R.color.note_stroke_lavender),
    ROSE("rose", "Mawar", R.color.note_rose, R.color.note_stroke_rose),
    PEACH("peach", "Persik", R.color.note_peach, R.color.note_stroke_peach),
    SLATE("slate", "Abu", R.color.note_slate, R.color.note_stroke_slate);

    companion object {
        fun fromKey(key: String?): NoteColor {
            return entries.firstOrNull { it.key == key } ?: DEFAULT
        }
    }
}

object NoteCategories {
    const val ALL = "Semua"
    val items = listOf("Umum", "Kerja", "Belajar", "Ide", "Belanja", "Pribadi")
    val filterItems = listOf(ALL) + items
}

enum class SortOrder(val key: String, val label: String) {
    UPDATED_DESC("updated_desc", "Terbaru Diubah"),
    CREATED_DESC("created_desc", "Terbaru Dibuat"),
    TITLE_ASC("title_asc", "Judul A–Z"),
    COLOR("color", "Warna");

    companion object {
        fun fromKey(key: String?): SortOrder {
            return entries.firstOrNull { it.key == key } ?: UPDATED_DESC
        }
    }
}

data class ChecklistItem(
    val text: String,
    val checked: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("text", text)
        put("checked", checked)
    }

    companion object {
        fun listToJsonString(items: List<ChecklistItem>): String {
            val array = JSONArray()
            items.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        fun listFromJsonString(raw: String?): MutableList<ChecklistItem> {
            val result = mutableListOf<ChecklistItem>()
            if (raw.isNullOrBlank()) return result
            try {
                val array = JSONArray(raw)
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val text = obj.optString("text", "")
                    val checked = obj.optBoolean("checked", false)
                    if (text.isNotBlank()) {
                        result.add(ChecklistItem(text = text, checked = checked))
                    }
                }
            } catch (_: JSONException) {
                // Return empty list on malformed data
            }
            return result
        }
    }
}

data class Note(
    val id: Long = 0L,
    val title: String = "",
    val content: String = "",
    val isChecklist: Boolean = false,
    val checklistJson: String = "[]",
    val category: String = "Umum",
    val colorKey: String = NoteColor.DEFAULT.key,
    val isPinned: Boolean = false,
    val status: NoteStatus = NoteStatus.ACTIVE,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val noteColor: NoteColor
        get() = NoteColor.fromKey(colorKey)

    fun checklistItems(): MutableList<ChecklistItem> =
        ChecklistItem.listFromJsonString(checklistJson)

    fun isEmptyContent(): Boolean {
        return title.isBlank() &&
            content.isBlank() &&
            checklistItems().isEmpty()
    }

    fun toBackupJson(): JSONObject = JSONObject().apply {
        put("title", title)
        put("content", content)
        put("isChecklist", isChecklist)
        put("checklistJson", checklistJson)
        put("category", category)
        put("colorKey", colorKey)
        put("isPinned", isPinned)
        put("status", status.dbValue)
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromBackupJson(obj: JSONObject): Note {
            val now = System.currentTimeMillis()
            return Note(
                id = 0L,
                title = obj.optString("title", ""),
                content = obj.optString("content", ""),
                isChecklist = obj.optBoolean("isChecklist", false),
                checklistJson = obj.optString("checklistJson", "[]"),
                category = obj.optString("category", "Umum").ifBlank { "Umum" },
                colorKey = NoteColor.fromKey(obj.optString("colorKey", "default")).key,
                isPinned = obj.optBoolean("isPinned", false),
                status = NoteStatus.fromDb(obj.optString("status", NoteStatus.ACTIVE.dbValue)),
                createdAt = obj.optLong("createdAt", now),
                updatedAt = obj.optLong("updatedAt", now)
            )
        }
    }
}
