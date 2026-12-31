package id.catatanku.app.ui

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import id.catatanku.app.R
import id.catatanku.app.data.NoteDatabaseHelper
import id.catatanku.app.databinding.ActivityNoteEditorBinding
import id.catatanku.app.model.ChecklistItem
import id.catatanku.app.model.Note
import id.catatanku.app.model.NoteCategories
import id.catatanku.app.model.NoteColor
import id.catatanku.app.model.NoteStatus
import id.catatanku.app.util.DateFormatter
import id.catatanku.app.util.NoteTextFormatter

class NoteEditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteEditorBinding
    private lateinit var db: NoteDatabaseHelper
    private lateinit var checklistAdapter: ChecklistAdapter

    private var noteId: Long = -1L
    private var currentStatus: NoteStatus = NoteStatus.ACTIVE
    private var isPinned: Boolean = false
    private var isChecklist: Boolean = false
    private var selectedCategory: String = NoteCategories.items.first()
    private var selectedColor: NoteColor = NoteColor.DEFAULT
    private var createdAt: Long = System.currentTimeMillis()
    private var updatedAt: Long = System.currentTimeMillis()

    private val checklistItems = mutableListOf<ChecklistItem>()
    private var hasExplicitlyDeletedOrClosed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = NoteDatabaseHelper.getInstance(this)
        noteId = intent.getLongExtra(EXTRA_NOTE_ID, -1L)

        val defaultCategory = intent.getStringExtra(EXTRA_DEFAULT_CATEGORY)
        if (!defaultCategory.isNullOrBlank() && NoteCategories.items.contains(defaultCategory)) {
            selectedCategory = defaultCategory
        }

        if (noteId > 0L) {
            val existing = db.getNoteById(noteId)
            if (existing != null) {
                populateFromNote(existing)
            } else {
                noteId = -1L
            }
        }

        setupToolbar()
        setupChecklist()
        setupColorPicker()
        setupListeners()
        applyModeUi()
        applyColorUi()
        updateCategoryUi()
        updateStats()
        updatePinMenuUi()
        updateArchiveMenuUi()
        updateTimestampUi()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                saveAndClose()
            }
        })
    }

    override fun onPause() {
        super.onPause()
        if (!hasExplicitlyDeletedOrClosed) {
            persistNote(showEmptyToast = false)
        }
    }

    private fun populateFromNote(note: Note) {
        binding.etTitle.setText(note.title)
        binding.etContent.setText(note.content)
        isChecklist = note.isChecklist
        isPinned = note.isPinned
        currentStatus = note.status
        selectedCategory = note.category
        selectedColor = note.noteColor
        createdAt = note.createdAt
        updatedAt = note.updatedAt
        checklistItems.clear()
        checklistItems.addAll(note.checklistItems())
    }

    private fun setupToolbar() {
        binding.editorToolbar.setNavigationOnClickListener {
            saveAndClose()
        }
        binding.editorToolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_pin -> {
                    isPinned = !isPinned
                    updatePinMenuUi()
                    true
                }
                R.id.action_mode -> {
                    toggleMode()
                    true
                }
                R.id.action_share -> {
                    shareCurrentNote()
                    true
                }
                R.id.action_duplicate -> {
                    duplicateCurrentNote()
                    true
                }
                R.id.action_archive -> {
                    toggleArchiveAndExit()
                    true
                }
                R.id.action_delete -> {
                    moveToTrashAndExit()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupChecklist() {
        checklistAdapter = ChecklistAdapter(checklistItems) {
            updateStats()
        }
        binding.rvChecklist.layoutManager = LinearLayoutManager(this)
        binding.rvChecklist.adapter = checklistAdapter

        binding.btnAddChecklistItem.setOnClickListener {
            addPendingChecklistInput()
        }

        binding.etNewChecklistItem.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addPendingChecklistInput()
                true
            } else {
                false
            }
        }
    }

    private fun addPendingChecklistInput() {
        val text = binding.etNewChecklistItem.text?.toString()?.trim().orEmpty()
        if (text.isNotEmpty()) {
            checklistAdapter.addItem(text)
            binding.etNewChecklistItem.setText("")
        }
    }

    private fun setupColorPicker() {
        binding.layoutColorPicker.removeAllViews()
        val density = resources.displayMetrics.density
        val dotSize = (density * 30).toInt()
        val margin = (density * 6).toInt()

        NoteColor.entries.forEach { color ->
            val container = FrameLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(dotSize, dotSize).apply {
                    marginEnd = margin
                }
                val bg = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(ContextCompat.getColor(this@NoteEditorActivity, color.bgColorRes))
                    val isSelected = color == selectedColor
                    val strokeWidthPx = (density * if (isSelected) 2.5f else 1f).toInt().coerceAtLeast(1)
                    val strokeColor = if (isSelected) {
                        ContextCompat.getColor(this@NoteEditorActivity, R.color.brand_primary)
                    } else {
                        ContextCompat.getColor(this@NoteEditorActivity, R.color.swatch_stroke)
                    }
                    setStroke(strokeWidthPx, strokeColor)
                }
                background = bg

                if (color == selectedColor) {
                    val check = ImageView(this@NoteEditorActivity).apply {
                        setImageResource(R.drawable.ic_check)
                        setColorFilter(ContextCompat.getColor(this@NoteEditorActivity, R.color.swatch_check))
                        layoutParams = FrameLayout.LayoutParams(
                            (density * 16).toInt(),
                            (density * 16).toInt(),
                            Gravity.CENTER
                        )
                    }
                    addView(check)
                }

                contentDescription = color.label
                setOnClickListener {
                    selectedColor = color
                    applyColorUi()
                    setupColorPicker()
                }
            }
            binding.layoutColorPicker.addView(container)
        }
    }

    private fun setupListeners() {
        binding.btnCategoryPicker.setOnClickListener {
            showCategoryDialog()
        }

        binding.btnSaveNote.setOnClickListener {
            val saved = persistNote(showEmptyToast = true)
            if (saved) {
                Toast.makeText(this, R.string.note_saved, Toast.LENGTH_SHORT).show()
            }
            hasExplicitlyDeletedOrClosed = true
            finish()
        }

        val statsWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = updateStats()
        }
        binding.etTitle.addTextChangedListener(statsWatcher)
        binding.etContent.addTextChangedListener(statsWatcher)
    }

    private fun toggleMode() {
        if (!isChecklist) {
            // Convert plain text lines into checklist items
            val lines = binding.etContent.text?.toString()
                .orEmpty()
                .lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            if (lines.isNotEmpty()) {
                checklistItems.clear()
                lines.forEach { checklistItems.add(ChecklistItem(text = it, checked = false)) }
                checklistAdapter.notifyDataSetChanged()
            }
            isChecklist = true
        } else {
            // Convert checklist items back into plain text
            val pending = binding.etNewChecklistItem.text?.toString()?.trim().orEmpty()
            if (pending.isNotEmpty()) {
                checklistAdapter.addItem(pending)
                binding.etNewChecklistItem.setText("")
            }
            val lines = checklistAdapter.getCurrentItems().joinToString("\n") { it.text }
            binding.etContent.setText(lines)
            isChecklist = false
        }
        applyModeUi()
        updateStats()
    }

    private fun applyModeUi() {
        if (isChecklist) {
            binding.etContent.visibility = View.GONE
            binding.layoutChecklist.visibility = View.VISIBLE
            binding.tvEditorModeBadge.text = getString(R.string.mode_checklist)
            binding.editorToolbar.menu.findItem(R.id.action_mode)?.setIcon(R.drawable.ic_notes)
        } else {
            binding.etContent.visibility = View.VISIBLE
            binding.layoutChecklist.visibility = View.GONE
            binding.tvEditorModeBadge.text = getString(R.string.mode_text)
            binding.editorToolbar.menu.findItem(R.id.action_mode)?.setIcon(R.drawable.ic_checklist)
        }
    }

    private fun applyColorUi() {
        val bgColor = ContextCompat.getColor(this, selectedColor.bgColorRes)
        binding.editorRoot.setBackgroundColor(bgColor)
        window.statusBarColor = bgColor
    }

    private fun updateCategoryUi() {
        binding.btnCategoryPicker.text = selectedCategory
    }

    private fun updatePinMenuUi() {
        val pinItem = binding.editorToolbar.menu.findItem(R.id.action_pin) ?: return
        pinItem.setIcon(if (isPinned) R.drawable.ic_pin else R.drawable.ic_pin_outline)
        pinItem.title = getString(if (isPinned) R.string.action_unpin else R.string.action_pin)
    }

    private fun updateArchiveMenuUi() {
        val archiveItem = binding.editorToolbar.menu.findItem(R.id.action_archive) ?: return
        if (currentStatus == NoteStatus.ARCHIVED) {
            archiveItem.title = getString(R.string.action_unarchive)
            archiveItem.setIcon(R.drawable.ic_unarchive)
        } else {
            archiveItem.title = getString(R.string.action_archive)
            archiveItem.setIcon(R.drawable.ic_archive)
        }
    }

    private fun updateTimestampUi() {
        binding.tvEditorUpdated.text = if (noteId > 0L) {
            DateFormatter.formatFull(updatedAt)
        } else {
            "Baru"
        }
    }

    private fun updateStats() {
        val title = binding.etTitle.text?.toString().orEmpty()
        val body = if (isChecklist) {
            checklistAdapter.getCurrentItems().joinToString(" ") { it.text }
        } else {
            binding.etContent.text?.toString().orEmpty()
        }
        val (words, chars) = NoteTextFormatter.countWordsAndChars(title, body)
        binding.tvWordCount.text = "$words kata • $chars"
    }

    private fun showCategoryDialog() {
        val categories = NoteCategories.items.toTypedArray()
        val currentIdx = categories.indexOf(selectedCategory).coerceAtLeast(0)
        MaterialAlertDialogBuilder(this)
            .setTitle("Pilih Kategori")
            .setSingleChoiceItems(categories, currentIdx) { dialog, which ->
                selectedCategory = categories[which]
                updateCategoryUi()
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun buildCurrentNote(): Note {
        val title = binding.etTitle.text?.toString()?.trim().orEmpty()
        val content = if (isChecklist) "" else binding.etContent.text?.toString().orEmpty()
        val finalChecklist = if (isChecklist) {
            val list = checklistAdapter.getCurrentItems().toMutableList()
            val pending = binding.etNewChecklistItem.text?.toString()?.trim().orEmpty()
            if (pending.isNotEmpty()) {
                list.add(ChecklistItem(text = pending, checked = false))
            }
            list
        } else {
            emptyList()
        }
        val now = System.currentTimeMillis()
        return Note(
            id = if (noteId > 0L) noteId else 0L,
            title = title,
            content = content,
            isChecklist = isChecklist,
            checklistJson = ChecklistItem.listToJsonString(finalChecklist),
            category = selectedCategory,
            colorKey = selectedColor.key,
            isPinned = isPinned,
            status = currentStatus,
            createdAt = createdAt,
            updatedAt = now
        )
    }

    private fun persistNote(showEmptyToast: Boolean): Boolean {
        val note = buildCurrentNote()
        if (note.isEmptyContent()) {
            if (noteId > 0L) {
                db.deletePermanently(noteId)
                noteId = -1L
            }
            if (showEmptyToast) {
                Toast.makeText(this, R.string.note_discarded, Toast.LENGTH_SHORT).show()
            }
            return false
        }

        if (noteId > 0L) {
            db.updateNote(note)
        } else {
            noteId = db.insertNote(note)
            createdAt = note.createdAt
        }
        updatedAt = note.updatedAt
        return true
    }

    private fun saveAndClose() {
        persistNote(showEmptyToast = true)
        hasExplicitlyDeletedOrClosed = true
        finish()
    }

    private fun shareCurrentNote() {
        val text = NoteTextFormatter.toShareText(buildCurrentNote())
        if (text.isBlank()) {
            Toast.makeText(this, "Tidak ada isi untuk dibagikan.", Toast.LENGTH_SHORT).show()
            return
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, binding.etTitle.text?.toString().orEmpty())
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser)))
    }

    private fun duplicateCurrentNote() {
        if (!persistNote(showEmptyToast = true)) return
        val saved = db.getNoteById(noteId) ?: return
        db.duplicateNote(saved)
        Toast.makeText(this, R.string.note_duplicated, Toast.LENGTH_SHORT).show()
    }

    private fun toggleArchiveAndExit() {
        if (!persistNote(showEmptyToast = true)) {
            hasExplicitlyDeletedOrClosed = true
            finish()
            return
        }
        val next = if (currentStatus == NoteStatus.ARCHIVED) NoteStatus.ACTIVE else NoteStatus.ARCHIVED
        db.setStatus(noteId, next)
        Toast.makeText(
            this,
            if (next == NoteStatus.ARCHIVED) R.string.note_archived else R.string.note_restored,
            Toast.LENGTH_SHORT
        ).show()
        hasExplicitlyDeletedOrClosed = true
        finish()
    }

    private fun moveToTrashAndExit() {
        if (noteId <= 0L) {
            hasExplicitlyDeletedOrClosed = true
            Toast.makeText(this, R.string.note_discarded, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        db.setStatus(noteId, NoteStatus.TRASH)
        Toast.makeText(this, R.string.note_moved_trash, Toast.LENGTH_SHORT).show()
        hasExplicitlyDeletedOrClosed = true
        finish()
    }

    companion object {
        const val EXTRA_NOTE_ID = "extra_note_id"
        const val EXTRA_DEFAULT_CATEGORY = "extra_default_category"
    }
}
