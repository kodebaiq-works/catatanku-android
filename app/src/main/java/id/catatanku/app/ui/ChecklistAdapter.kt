package id.catatanku.app.ui

import android.graphics.Paint
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import id.catatanku.app.databinding.ItemChecklistRowBinding
import id.catatanku.app.model.ChecklistItem

class ChecklistAdapter(
    private val items: MutableList<ChecklistItem>,
    private val onItemsChanged: () -> Unit
) : RecyclerView.Adapter<ChecklistAdapter.ItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemChecklistRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun addItem(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        items.add(ChecklistItem(text = clean, checked = false))
        notifyItemInserted(items.lastIndex)
        onItemsChanged()
    }

    fun getCurrentItems(): List<ChecklistItem> {
        return items.filter { it.text.isNotBlank() }
    }

    inner class ItemViewHolder(
        private val binding: ItemChecklistRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private var textWatcher: TextWatcher? = null

        fun bind(item: ChecklistItem) {
            textWatcher?.let { binding.etItemText.removeTextChangedListener(it) }
            binding.cbItemDone.setOnCheckedChangeListener(null)

            binding.cbItemDone.isChecked = item.checked
            binding.etItemText.setText(item.text)
            applyStrikethrough(item.checked)

            binding.cbItemDone.setOnCheckedChangeListener { _, isChecked ->
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    items[pos] = items[pos].copy(checked = isChecked)
                    applyStrikethrough(isChecked)
                    onItemsChanged()
                }
            }

            val watcher = object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) {
                    val pos = bindingAdapterPosition
                    if (pos != RecyclerView.NO_POSITION) {
                        items[pos] = items[pos].copy(text = s?.toString() ?: "")
                        onItemsChanged()
                    }
                }
            }
            textWatcher = watcher
            binding.etItemText.addTextChangedListener(watcher)

            binding.btnRemoveItem.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    items.removeAt(pos)
                    notifyItemRemoved(pos)
                    notifyItemRangeChanged(pos, items.size - pos)
                    onItemsChanged()
                }
            }
        }

        private fun applyStrikethrough(checked: Boolean) {
            if (checked) {
                binding.etItemText.paintFlags =
                    binding.etItemText.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.etItemText.alpha = 0.55f
            } else {
                binding.etItemText.paintFlags =
                    binding.etItemText.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.etItemText.alpha = 1.0f
            }
        }
    }
}
