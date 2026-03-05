package com.example.smartprinter.ui.printListFragment

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.smartprinter.data.localData.PrintListData
import com.example.smartprinter.databinding.PrintListItemBinding
import java.io.File

class PrintListAdapters : RecyclerView.Adapter<PrintListAdapters.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            PrintListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {


        val item = differ.currentList[position]
        holder.binding.position.text = "Position ${position + 1}"
        holder.binding.delete.setOnClickListener {
            onDelete?.invoke(item)
        }
        holder.binding.editeImage.setOnClickListener {
            onEdit?.invoke(item)

        }
        holder.binding.arrangePosition.setOnClickListener {
            onArrange?.invoke(position)
        }


        Glide.with(holder.binding.root.context).load(File(item.path))
            .into(holder.binding.image)


    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }


    val diffCallback = object : DiffUtil.ItemCallback<PrintListData>() {
        override fun areItemsTheSame(
            oldItem: PrintListData,
            newItem: PrintListData
        ): Boolean {
            return oldItem.path == newItem.path
        }

        override fun areContentsTheSame(
            oldItem: PrintListData,
            newItem: PrintListData
        ): Boolean {
            return oldItem == newItem
        }
    }
    val differ = AsyncListDiffer(this, diffCallback)
    var onDelete: ((PrintListData) -> Unit)? = null
    var onEdit: ((PrintListData) -> Unit)? = null
    var onArrange: ((Int) -> Unit)? = null

    inner class ViewHolder(val binding: PrintListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {


    }
}