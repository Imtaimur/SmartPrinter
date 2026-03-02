package com.example.smartprinter.ui.onBoarding

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.smartprinter.R
import com.example.smartprinter.data.model.onBoardingModel
import com.example.smartprinter.databinding.OnboardingItemBinding

class OnBoardingAdapter(
    val list: List<onBoardingModel>
) : RecyclerView.Adapter<OnBoardingAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            OnboardingItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)

    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val item = list[position]


        holder.binding.onBoardImage.setImageResource(item.image)
        holder.binding.obHeading.text = item.heading
        holder.binding.obDescription.text = item.description
        if (position == list.size - 1)
        {
            holder.binding.nextIcon.setImageResource(R.drawable.tick_icon)
        }


        holder.binding.skipBtn.setOnClickListener {
            skipClick?.invoke()
        }

        holder.binding.nextIcon.setOnClickListener {
            onNextClick?.invoke()
        }


    }

    override fun getItemCount(): Int {
        return list.size
    }

    var onNextClick: (() -> Unit)? = null
    var skipClick: (() -> Unit)? = null


    inner class ViewHolder(val binding: OnboardingItemBinding) :
        RecyclerView.ViewHolder(binding.root) {


    }

}