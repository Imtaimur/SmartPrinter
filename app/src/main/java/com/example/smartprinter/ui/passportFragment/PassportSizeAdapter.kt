package com.example.smartprinter.ui.passportFragment

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.smartprinter.data.localData.PassportSize
import com.example.smartprinter.databinding.PassportSizeItemBinding

class PassportSizeAdapter(
    private val list: List<PassportSize>,
    private val onClick: (PassportSize) -> Unit


) : RecyclerView.Adapter<PassportSizeAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            PassportSizeItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)


    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val items = list[position]
        holder.binding.label.text = items.label
        holder.binding.sizeImage.setImageResource(items.img)

        holder.binding.root.setOnClickListener {

            onClick.invoke(items)


        }


    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class ViewHolder(val binding: PassportSizeItemBinding) :
        RecyclerView.ViewHolder(binding.root) {


    }
}