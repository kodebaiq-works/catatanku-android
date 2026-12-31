package id.catatanku.app.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import id.catatanku.app.R
import id.catatanku.app.data.NoteDatabaseHelper
import id.catatanku.app.data.NotePreferences
import id.catatanku.app.databinding.ActivityMainBinding
import id.catatanku.app.databinding.BottomSheetMenuBinding
import id.catatanku.app.databinding.BottomSheetNoteActionsBinding
import id.catatanku.app.model.Note
import id.catatanku.app.model.NoteCategories
import id.catatanku.app.model.NoteStatus
import id.catatanku.app.model.SortOrder
import id.catatanku.app.util.DateFormatter
import id.catatanku.app.util.NoteTextFormatter
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: NoteDatabaseHelper
    private lateinit var prefs: NotePreferences
    private lateinit var noteAdapter: NoteAdapter

    private var currentStatus: NoteStatus = NoteStatus.ACTIVE
    private var selectedCategory: String = NoteCategories.ALL
    private var searchQuery: String = ""

    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        try {
            val json = db.exportBackupJsonString()
            contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            }
            Toast.makeText(this, "Backup catatan berhasil disimpan!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal mengekspor: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    private val importLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        try {
            val text = contentResolver.openInputStream(uri)?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
            }.orEmpty()
            val count = db.importBackupJsonString(text)
            Toast.makeText(this, "Berhasil mengimpor $count catatan.", Toast.LENGTH_SHORT).show()
            loadNotes()
        } catch (e: Exception) {
            Toast.makeText(this, "File backup tidak valid.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = NoteDatabaseHelper.getInstance(this)
        prefs = NotePreferences(this)

        setupRecyclerView()
        setupCategoryChips()
        setupSearch()
        setupButtons()
        updateLayoutToggleIcon()
        updateThemeIcon()
        updateSectionHeader()
    }

    override fun onResume() {
        super.onResume()
        loadNotes()
    }

    private fun setupRecyclerView() {
        noteAdapter = NoteAdapter(
            onNoteClick = { note ->
                if (note.status == NoteStatus.TRASH) {
                    showNoteActionsSheet(note)
                } else {
                    openEditor(note.id)
                }
            },
            onNoteLongClick = { note ->
                showNoteActionsSheet(note)
            }
        )
        binding.rvNotes.adapter = noteAdapter
        applyRecyclerLayoutManager()
    }

    private fun applyRecyclerLayoutManager() {
        binding.rvNotes.layoutManager = if (prefs.isGridView) {
            StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL).apply {
                gapStrategy = StaggeredGridLayoutManager.GAP_HANDLING_MOVE_ITEMS_BETWEEN_SPANS
            }
        } else {
            LinearLayoutManager(this)
        }
    }

    private fun setupCategoryChips() {
        binding.chipGroupCategories.removeAllViews()
        NoteCategories.filterItems.forEachIndexed { index, category ->
            val chip = Chip(this).apply {
                id = View.generateViewId()
                text = category
                isCheckable = true
                isChecked = (index == 0)
                setChipBackgroundColorResource(R.color.chip_bg_selector)
                setTextColor(androidx.core.content.ContextCompat.getColorStateList(this@MainActivity, R.color.chip_text_selector))
                chipStrokeWidth = 0f
                isCheckedIconVisible = false
                chipCornerRadius = resources.displayMetrics.density * 20f
                textSize = 13f
                setEnsureMinTouchTargetSize(false)
                setOnClickListener {
                    selectedCategory = category
                    loadNotes()
                }
            }
            binding.chipGroupCategories.addView(chip)
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s?.toString().orEmpty()
                binding.btnClearSearch.visibility = if (searchQuery.isEmpty()) View.GONE else View.VISIBLE
                loadNotes()
            }
        })

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.setText("")
        }
    }

    private fun setupButtons() {
        binding.fabAdd.setOnClickListener {
            openEditor(noteId = -1L)
        }

        binding.btnMenu.setOnClickListener {
            showMenuSheet()
        }

        binding.btnTheme.setOnClickListener {
            val isDarkNow = (resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES
            prefs.themeMode = if (isDarkNow) {
                NotePreferences.THEME_LIGHT
            } else {
                NotePreferences.THEME_DARK
            }
            updateThemeIcon()
        }

        binding.btnToggleLayout.setOnClickListener {
            prefs.isGridView = !prefs.isGridView
            updateLayoutToggleIcon()
            applyRecyclerLayoutManager()
        }

        binding.btnEmptyTrash.setOnClickListener {
            confirmEmptyTrash()
        }
    }

    private fun updateLayoutToggleIcon() {
        binding.btnToggleLayout.setImageResource(
            if (prefs.isGridView) R.drawable.ic_list else R.drawable.ic_grid
        )
    }

    private fun updateThemeIcon() {
        val isDarkNow = (resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        binding.btnTheme.setImageResource(
            if (isDarkNow) R.drawable.ic_light_mode else R.drawable.ic_dark_mode
        )
    }

    private fun updateSectionHeader() {
        when (currentStatus) {
            NoteStatus.ACTIVE -> {
                binding.tvHeaderTitle.text = getString(R.string.app_name)
                binding.scrollCategories.visibility = View.VISIBLE
                binding.layoutSectionBanner.visibility = View.GONE
                binding.fabAdd.show()
            }
            NoteStatus.ARCHIVED -> {
                binding.tvHeaderTitle.text = getString(R.string.section_archive)
                binding.scrollCategories.visibility = View.GONE
                binding.layoutSectionBanner.visibility = View.VISIBLE
                binding.tvBannerText.text = getString(R.string.archive_banner)
                binding.btnEmptyTrash.visibility = View.GONE
                binding.fabAdd.hide()
            }
            NoteStatus.TRASH -> {
                binding.tvHeaderTitle.text = getString(R.string.section_trash)
                binding.scrollCategories.visibility = View.GONE
                binding.layoutSectionBanner.visibility = View.VISIBLE
                binding.tvBannerText.text = getString(R.string.trash_banner)
                binding.btnEmptyTrash.visibility = View.VISIBLE
                binding.fabAdd.hide()
            }
        }
    }

    private fun loadNotes() {
        val notes = db.getNotes(
            status = currentStatus,
            category = selectedCategory,
            query = searchQuery,
            sortOrder = prefs.sortOrder
        )
        noteAdapter.submitList(notes)

        val pinnedCount = notes.count { it.isPinned }
        binding.tvNoteCount.text = when {
            currentStatus == NoteStatus.ACTIVE && pinnedCount > 0 ->
                "${notes.size} catatan • $pinnedCount disematkan"
            else -> "${notes.size} catatan"
        }

        binding.btnEmptyTrash.isEnabled = notes.isNotEmpty()
        binding.btnEmptyTrash.alpha = if (notes.isNotEmpty()) 1f else 0.45f

        if (notes.isEmpty()) {
            binding.layoutEmpty.visibility = View.VISIBLE
            binding.rvNotes.visibility = View.GONE
            when {
                searchQuery.isNotBlank() -> {
                    binding.tvEmptyTitle.text = getString(R.string.empty_search_title)
                    binding.tvEmptySubtitle.text = getString(R.string.empty_search_subtitle)
                }
                currentStatus == NoteStatus.ARCHIVED -> {
                    binding.tvEmptyTitle.text = getString(R.string.empty_archive_title)
                    binding.tvEmptySubtitle.text = getString(R.string.empty_archive_subtitle)
                }
                currentStatus == NoteStatus.TRASH -> {
                    binding.tvEmptyTitle.text = getString(R.string.empty_trash_title)
                    binding.tvEmptySubtitle.text = getString(R.string.empty_trash_subtitle)
                }
                else -> {
                    binding.tvEmptyTitle.text = getString(R.string.empty_title)
                    binding.tvEmptySubtitle.text = getString(R.string.empty_subtitle)
                }
            }
        } else {
            binding.layoutEmpty.visibility = View.GONE
            binding.rvNotes.visibility = View.VISIBLE
        }
    }

    private fun openEditor(noteId: Long) {
        val intent = Intent(this, NoteEditorActivity::class.java).apply {
            if (noteId > 0L) {
                putExtra(NoteEditorActivity.EXTRA_NOTE_ID, noteId)
            } else if (selectedCategory != NoteCategories.ALL) {
                putExtra(NoteEditorActivity.EXTRA_DEFAULT_CATEGORY, selectedCategory)
            }
        }
        startActivity(intent)
    }

    private fun showMenuSheet() {
        val dialog = BottomSheetDialog(this)
        val sheet = BottomSheetMenuBinding.inflate(layoutInflater)
        dialog.setContentView(sheet.root)

        sheet.tvCountActive.text = db.countByStatus(NoteStatus.ACTIVE).toString()
        sheet.tvCountArchive.text = db.countByStatus(NoteStatus.ARCHIVED).toString()
        sheet.tvCountTrash.text = db.countByStatus(NoteStatus.TRASH).toString()
        sheet.tvCurrentSort.text = prefs.sortOrder.label
        sheet.tvCurrentTheme.text = prefs.themeLabel()

        sheet.rowFolderNotes.setOnClickListener {
            currentStatus = NoteStatus.ACTIVE
            updateSectionHeader()
            loadNotes()
            dialog.dismiss()
        }
        sheet.rowFolderArchive.setOnClickListener {
            currentStatus = NoteStatus.ARCHIVED
            updateSectionHeader()
            loadNotes()
            dialog.dismiss()
        }
        sheet.rowFolderTrash.setOnClickListener {
            currentStatus = NoteStatus.TRASH
            updateSectionHeader()
            loadNotes()
            dialog.dismiss()
        }
        sheet.rowSort.setOnClickListener {
            dialog.dismiss()
            showSortDialog()
        }
        sheet.rowTheme.setOnClickListener {
            dialog.dismiss()
            showThemeDialog()
        }
        sheet.rowExport.setOnClickListener {
            dialog.dismiss()
            val fileName = "Catatanku_Backup_${DateFormatter.formatFileDate()}.json"
            exportLauncher.launch(fileName)
        }
        sheet.rowImport.setOnClickListener {
            dialog.dismiss()
            importLauncher.launch(arrayOf("application/json", "text/plain"))
        }
        sheet.rowAbout.setOnClickListener {
            dialog.dismiss()
            showAboutDialog()
        }

        dialog.show()
    }

    private fun showSortDialog() {
        val orders = SortOrder.entries
        val labels = orders.map { it.label }.toTypedArray()
        val checked = orders.indexOf(prefs.sortOrder)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.menu_sort)
            .setSingleChoiceItems(labels, checked) { d, which ->
                prefs.sortOrder = orders[which]
                loadNotes()
                d.dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showThemeDialog() {
        val labels = arrayOf("Ikuti Sistem", "Mode Terang", "Mode Gelap")
        val checked = prefs.themeMode
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.menu_theme)
            .setSingleChoiceItems(labels, checked) { d, which ->
                prefs.themeMode = which
                updateThemeIcon()
                d.dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showAboutDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Catatanku v1.0")
            .setMessage(
                "Aplikasi catatan 100% Native Android (Kotlin + Material 3 + SQLite).\n\n" +
                    "• Berjalan penuh secara offline.\n" +
                    "• Mendukung catatan teks, checklist, warna pastel, pin, pencarian instan, arsip, sampah, dan backup JSON.\n" +
                    "• Tidak mengirim data ke server mana pun."
            )
            .setPositiveButton(R.string.close, null)
            .show()
    }

    private fun showNoteActionsSheet(note: Note) {
        val dialog = BottomSheetDialog(this)
        val sheet = BottomSheetNoteActionsBinding.inflate(layoutInflater)
        dialog.setContentView(sheet.root)

        sheet.tvActionSheetTitle.text = note.title.ifBlank { "Catatan tanpa judul" }

        when (note.status) {
            NoteStatus.ACTIVE -> {
                sheet.tvActionPin.text = getString(
                    if (note.isPinned) R.string.action_unpin else R.string.action_pin
                )
                sheet.ivActionPin.setImageResource(
                    if (note.isPinned) R.drawable.ic_pin else R.drawable.ic_pin_outline
                )
                sheet.actionRowPin.visibility = View.VISIBLE
                sheet.actionRowShare.visibility = View.VISIBLE
                sheet.actionRowDuplicate.visibility = View.VISIBLE
                sheet.actionRowArchive.visibility = View.VISIBLE
                sheet.tvActionArchive.text = getString(R.string.action_archive)
                sheet.ivActionArchive.setImageResource(R.drawable.ic_archive)
                sheet.actionRowRestore.visibility = View.GONE
                sheet.tvActionDelete.text = getString(R.string.action_delete)
            }
            NoteStatus.ARCHIVED -> {
                sheet.actionRowPin.visibility = View.GONE
                sheet.actionRowShare.visibility = View.VISIBLE
                sheet.actionRowDuplicate.visibility = View.VISIBLE
                sheet.actionRowArchive.visibility = View.VISIBLE
                sheet.tvActionArchive.text = getString(R.string.action_unarchive)
                sheet.ivActionArchive.setImageResource(R.drawable.ic_unarchive)
                sheet.actionRowRestore.visibility = View.GONE
                sheet.tvActionDelete.text = getString(R.string.action_delete)
            }
            NoteStatus.TRASH -> {
                sheet.actionRowPin.visibility = View.GONE
                sheet.actionRowShare.visibility = View.GONE
                sheet.actionRowDuplicate.visibility = View.GONE
                sheet.actionRowArchive.visibility = View.GONE
                sheet.actionRowRestore.visibility = View.VISIBLE
                sheet.tvActionDelete.text = getString(R.string.action_delete_forever)
            }
        }

        sheet.actionRowPin.setOnClickListener {
            db.setPinned(note.id, !note.isPinned)
            loadNotes()
            dialog.dismiss()
        }

        sheet.actionRowShare.setOnClickListener {
            dialog.dismiss()
            shareNote(note)
        }

        sheet.actionRowDuplicate.setOnClickListener {
            db.duplicateNote(note)
            loadNotes()
            Toast.makeText(this, R.string.note_duplicated, Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        sheet.actionRowArchive.setOnClickListener {
            dialog.dismiss()
            val prevStatus = note.status
            val newStatus = if (note.status == NoteStatus.ARCHIVED) NoteStatus.ACTIVE else NoteStatus.ARCHIVED
            db.setStatus(note.id, newStatus)
            loadNotes()
            val msg = if (newStatus == NoteStatus.ARCHIVED) R.string.note_archived else R.string.note_restored
            Snackbar.make(binding.rootCoordinator, msg, Snackbar.LENGTH_LONG)
                .setAction(R.string.undo) {
                    db.setStatus(note.id, prevStatus)
                    loadNotes()
                }
                .show()
        }

        sheet.actionRowRestore.setOnClickListener {
            db.setStatus(note.id, NoteStatus.ACTIVE)
            loadNotes()
            Toast.makeText(this, R.string.note_restored, Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        sheet.actionRowDelete.setOnClickListener {
            dialog.dismiss()
            if (note.status == NoteStatus.TRASH) {
                confirmDeleteForever(note)
            } else {
                val prevStatus = note.status
                db.setStatus(note.id, NoteStatus.TRASH)
                loadNotes()
                Snackbar.make(binding.rootCoordinator, R.string.note_moved_trash, Snackbar.LENGTH_LONG)
                    .setAction(R.string.undo) {
                        db.setStatus(note.id, prevStatus)
                        loadNotes()
                    }
                    .show()
            }
        }

        dialog.show()
    }

    private fun shareNote(note: Note) {
        val text = NoteTextFormatter.toShareText(note)
        if (text.isBlank()) return
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, note.title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser)))
    }

    private fun confirmDeleteForever(note: Note) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus permanen?")
            .setMessage("Catatan ini akan dihapus selamanya dan tidak bisa dipulihkan.")
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                db.deletePermanently(note.id)
                loadNotes()
                Toast.makeText(this, R.string.note_deleted_forever, Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun confirmEmptyTrash() {
        val trashCount = db.countByStatus(NoteStatus.TRASH)
        if (trashCount == 0) return
        MaterialAlertDialogBuilder(this)
            .setTitle("Kosongkan sampah?")
            .setMessage("Sebanyak $trashCount catatan di sampah akan dihapus permanen.")
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                db.emptyTrash()
                loadNotes()
                Toast.makeText(this, R.string.trash_emptied, Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}
