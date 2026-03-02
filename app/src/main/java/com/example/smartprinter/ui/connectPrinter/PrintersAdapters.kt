package com.example.smartprinter.ui.connectPrinter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.smartprinter.data.localData.Printers

class PrintersAdapters(
    val printers: List<Printers>,
    val onClick:(Printers)->Unit


): RecyclerView.Adapter<PrintersAdapters.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(view)

    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.tvName.text = printers[position].name
    }

    override fun getItemCount(): Int {
        return printers.size
    }

    inner class ViewHolder(ItemView: View): RecyclerView.ViewHolder(ItemView) {
        val tvName: TextView = itemView.findViewById(android.R.id.text1)

        init {
            itemView.setOnClickListener {
                onClick(printers[adapterPosition])
            }

        }
    }
}