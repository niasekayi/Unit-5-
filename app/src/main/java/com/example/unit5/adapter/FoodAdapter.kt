package com.example.unit5.adapter

import android.net.Uri
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.unit5.R
import com.example.unit5.data.FoodEntry
import com.example.unit5.databinding.ItemFoodEntryBinding
import java.util.Date

class FoodAdapter(
    private val onDeleteClick: (FoodEntry) -> Unit
) : ListAdapter<FoodEntry, FoodAdapter.FoodViewHolder>(FoodDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val binding = ItemFoodEntryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class FoodViewHolder(
        private val binding: ItemFoodEntryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: FoodEntry) {
            binding.tvFoodName.text = entry.foodName
            binding.tvMealCategory.text = entry.mealType
            binding.tvCalories.text = "${entry.calories} kcal"
            binding.tvMacros.text = "P: ${formatNum(entry.protein)}g • C: ${formatNum(entry.carbohydrates)}g • F: ${formatNum(entry.fat)}g"

            // Format date & time
            val dateStr = DateFormat.format("MMM d, h:mm a", Date(entry.date)).toString()
            binding.tvTime.text = dateStr

            // Meal category styling
            val context = binding.root.context
            when (entry.mealType.lowercase()) {
                "breakfast" -> {
                    binding.tvMealCategory.background = ContextCompat.getDrawable(context, R.drawable.bg_tag_breakfast)
                    binding.tvMealCategory.setTextColor(ContextCompat.getColor(context, R.color.breakfast_tag))
                }
                "lunch" -> {
                    binding.tvMealCategory.background = ContextCompat.getDrawable(context, R.drawable.bg_tag_lunch)
                    binding.tvMealCategory.setTextColor(ContextCompat.getColor(context, R.color.lunch_tag))
                }
                "dinner" -> {
                    binding.tvMealCategory.background = ContextCompat.getDrawable(context, R.drawable.bg_tag_dinner)
                    binding.tvMealCategory.setTextColor(ContextCompat.getColor(context, R.color.dinner_tag))
                }
                else -> { // Snack
                    binding.tvMealCategory.background = ContextCompat.getDrawable(context, R.drawable.bg_tag_snack)
                    binding.tvMealCategory.setTextColor(ContextCompat.getColor(context, R.color.snack_tag))
                }
            }

            // Photo Thumbnail
            if (!entry.photoUri.isNullOrEmpty()) {
                try {
                    val uri = Uri.parse(entry.photoUri)
                    binding.ivFoodPhoto.setImageURI(uri)
                    binding.ivFoodPhoto.visibility = View.VISIBLE
                } catch (e: Exception) {
                    binding.ivFoodPhoto.visibility = View.GONE
                }
            } else {
                binding.ivFoodPhoto.visibility = View.GONE
            }

            // Delete click listener
            binding.btnDelete.setOnClickListener {
                onDeleteClick(entry)
            }
        }

        private fun formatNum(num: Double): String {
            return if (num % 1.0 == 0.0) {
                num.toInt().toString()
            } else {
                String.format("%.1f", num)
            }
        }
    }

    class FoodDiffCallback : DiffUtil.ItemCallback<FoodEntry>() {
        override fun areItemsTheSame(oldItem: FoodEntry, newItem: FoodEntry): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: FoodEntry, newItem: FoodEntry): Boolean {
            return oldItem == newItem
        }
    }
}
