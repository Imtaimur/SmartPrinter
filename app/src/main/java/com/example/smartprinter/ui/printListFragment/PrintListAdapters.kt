package com.example.smartprinter.ui.printListFragment

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.smartprinter.data.localData.PrintListData
import com.example.smartprinter.databinding.PrintListItemBinding
import java.io.File
import kotlin.math.abs
import kotlin.math.min

class PrintListAdapters(
    private val items: MutableList<PrintListData> = mutableListOf()
) : RecyclerView.Adapter<PrintListAdapters.ViewHolder>() {

    var onDelete: ((PrintListData) -> Unit)? = null
    var onEdit: ((PrintListData) -> Unit)? = null
    var itemTouchHelper: ItemTouchHelper? = null

    // Set a new list (for ViewModel updates)
    fun setItems(newItems: List<PrintListData>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            PrintListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        // Update position text
        holder.binding.position.text = "Position ${position + 1}"

        holder.binding.delete.setOnClickListener { onDelete?.invoke(item) }
        holder.binding.editeImage.setOnClickListener { onEdit?.invoke(item) }

        holder.binding.arrangePosition.setOnLongClickListener {
            itemTouchHelper?.startDrag(holder)
            true
        }

        Glide.with(holder.binding.root.context).load(File(item.path)).into(holder.binding.image)
    }

    override fun getItemCount(): Int = items.size

    // Move item for drag-and-drop
    fun moveItem(fromPosition: Int, toPosition: Int) {
        if (fromPosition == toPosition) return
        val item = items.removeAt(fromPosition)
        items.add(toPosition, item)
        notifyItemMoved(fromPosition, toPosition)
        notifyItemRangeChanged(min(fromPosition, toPosition), abs(toPosition - fromPosition) + 1)
    }

    inner class ViewHolder(val binding: PrintListItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}