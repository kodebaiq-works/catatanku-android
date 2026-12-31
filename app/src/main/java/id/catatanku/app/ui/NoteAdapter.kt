package id.catatanku.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import id.catatanku.app.R
import id.catatanku.app.databinding.ItemNoteCardBinding
import id.catatanku.app.model.Note
import id.catatanku.app.util.DateFormatter
import id.catatanku.app.util.NoteTextFormatter

class NoteAdapter(
    private val onNoteClick: (Note) -> Unit,
    private val onNoteLongClick: (Note) -> Unit
) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NoteViewHolder(
        private val binding: ItemNoteCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(note: Note) {
            val context = binding.root.context
            val palette = note.noteColor

            binding.cardNote.setCardBackgroundColor(ContextCompat.getColor(context, palette.bgColorRes))
            val strokeColorRes = if (note.isPinned) R.color.brand_primary else palette.strokeColorRes
            binding.cardNote.strokeColor = ContextCompat.getColor(context, strokeColorRes)
            binding.cardNote.strokeWidth = if (note.isPinned) {
                (context.resources.displayMetrics.density * 1.5f).toInt().coerceAtLeast(2)
            } else {
                (context.resources.displayMetrics.density * 1f).toInt().coerceAtLeast(1)
            }

            if (note.title.isNotBlank()) {
                binding.tvCardTitle.visibility = View.VISIBLE
                binding.tvCardTitle.text = note.title
            } else {
                binding.tvCardTitle.visibility = View.GONE
            }

            binding.ivCardPin.visibility = if (note.isPinned) View.VISIBLE else View.GONE

            val preview = NoteTextFormatter.toCardPreview(note)
            if (preview.isNotBlank()) {
                binding.tvCardBody.visibility = View.VISIBLE
                binding.tvCardBody.text = preview
            } else {
                binding.tvCardBody.visibility = View.GONE
            }

            if (note.isChecklist) {
                val items = note.checklistItems()
                val done = items.count { it.checked }
                binding.tvCardProgress.visibility = View.VISIBLE
                binding.tvCardProgress.text = if (items.isEmpty()) {
                    "Checklist"
                } else {
                    "✓ $done/${items.size} selesai"
                }
            } else {
                binding.tvCardProgress.visibility = View.GONE
            }

            binding.tvCardCategory.text = note.category
            binding.tvCardTime.text = DateFormatter.formatRelative(note.updatedAt)

            binding.cardNote.setOnClickListener {
                onNoteClick(note)
            }
            binding.cardNote.setOnLongClickListener {
                onNoteLongClick(note)
                true
            }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean =
            oldItem == newItem
    }
}
