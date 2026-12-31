package id.catatanku.app.util

import id.catatanku.app.model.Note
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val localeId = Locale.forLanguageTag("id-ID")

    fun formatRelative(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        if (diff < 60_000L) return "Baru saja"
        if (diff < 3_600_000L) return "${diff / 60_000L} mnt lalu"

        val calNow = Calendar.getInstance()
        val calThen = Calendar.getInstance().apply { timeInMillis = timestamp }
        val sameYear = calNow.get(Calendar.YEAR) == calThen.get(Calendar.YEAR)
        val sameDay = sameYear && calNow.get(Calendar.DAY_OF_YEAR) == calThen.get(Calendar.DAY_OF_YEAR)

        if (sameDay) {
            return "Hari ini ${SimpleDateFormat("HH:mm", localeId).format(Date(timestamp))}"
        }

        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val isYesterday = yesterday.get(Calendar.YEAR) == calThen.get(Calendar.YEAR) &&
            yesterday.get(Calendar.DAY_OF_YEAR) == calThen.get(Calendar.DAY_OF_YEAR)
        if (isYesterday) return "Kemarin"

        val pattern = if (sameYear) "d MMM" else "d MMM yyyy"
        return SimpleDateFormat(pattern, localeId).format(Date(timestamp))
    }

    fun formatFull(timestamp: Long): String {
        return SimpleDateFormat("d MMM yyyy, HH:mm", localeId).format(Date(timestamp))
    }

    fun formatFileDate(): String {
        return SimpleDateFormat("yyyyMMdd_HHmm", localeId).format(Date())
    }
}

object NoteTextFormatter {

    fun toShareText(note: Note): String {
        val sb = StringBuilder()
        if (note.title.isNotBlank()) {
            sb.append(note.title.trim())
            sb.append("\n\n")
        }
        if (note.isChecklist) {
            val items = note.checklistItems()
            items.forEachIndexed { index, item ->
                val mark = if (item.checked) "[x]" else "[ ]"
                sb.append("$mark ${item.text}")
                if (index < items.lastIndex) sb.append("\n")
            }
        } else {
            sb.append(note.content.trim())
        }
        return sb.toString().trim()
    }

    fun toCardPreview(note: Note): String {
        return if (note.isChecklist) {
            val items = note.checklistItems()
            if (items.isEmpty()) return "Checklist kosong"
            items.take(6).joinToString("\n") { item ->
                val bullet = if (item.checked) "☑" else "☐"
                "$bullet ${item.text}"
            }
        } else {
            note.content.trim()
        }
    }

    fun countWordsAndChars(title: String, bodyText: String): Pair<Int, Int> {
        val combined = "$title $bodyText".trim()
        val chars = combined.length
        val words = if (combined.isEmpty()) {
            0
        } else {
            combined.split(Regex("\\s+")).count { it.isNotBlank() }
        }
        return words to chars
    }
}
