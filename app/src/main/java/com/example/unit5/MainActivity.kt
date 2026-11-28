package com.example.unit5

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.unit5.adapter.FoodAdapter
import com.example.unit5.data.AppDatabase
import com.example.unit5.data.FoodEntry
import com.example.unit5.databinding.ActivityMainBinding
import com.example.unit5.ui.AddFoodActivity
import com.example.unit5.ui.StatisticsActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: FoodAdapter
    private val database by lazy { AppDatabase.getDatabase(this) }
    private val calorieGoal = 2000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        observeDatabase()
    }

    private fun setupRecyclerView() {
        adapter = FoodAdapter(
            onDeleteClick = { entry ->
                showDeleteConfirmationDialog(entry)
            }
        )
        binding.rvFoodEntries.layoutManager = LinearLayoutManager(this)
        binding.rvFoodEntries.adapter = adapter
    }

    private fun setupListeners() {
        binding.fabAddFood.setOnClickListener {
            val intent = Intent(this, AddFoodActivity::class.java)
            startActivity(intent)
        }

        binding.btnStats.setOnClickListener {
            val intent = Intent(this, StatisticsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun observeDatabase() {
        lifecycleScope.launch {
            database.foodEntryDao().getAllEntries().collectLatest { entries ->
                adapter.submitList(entries)

                if (entries.isEmpty()) {
                    binding.tvEmptyState.visibility = View.VISIBLE
                    binding.rvFoodEntries.visibility = View.GONE
                } else {
                    binding.tvEmptyState.visibility = View.GONE
                    binding.rvFoodEntries.visibility = View.VISIBLE
                }

                updateTodayTotals(entries)
            }
        }
    }

    private fun updateTodayTotals(allEntries: List<FoodEntry>) {
        val startOfToday = getStartOfTodayTimestamp()
        val todayEntries = allEntries.filter { it.date >= startOfToday }

        val totalCalories = todayEntries.sumOf { it.calories }
        val totalProtein = todayEntries.sumOf { it.protein }
        val totalCarbs = todayEntries.sumOf { it.carbohydrates }
        val totalFat = todayEntries.sumOf { it.fat }

        binding.tvCalorieProgressText.text = "$totalCalories / $calorieGoal kcal"
        binding.progressBarCalories.max = calorieGoal
        binding.progressBarCalories.progress = totalCalories.coerceAtMost(calorieGoal)

        binding.tvTotalProtein.text = formatMacro(totalProtein)
        binding.tvTotalCarbs.text = formatMacro(totalCarbs)
        binding.tvTotalFat.text = formatMacro(totalFat)
    }

    private fun getStartOfTodayTimestamp(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    private fun formatMacro(value: Double): String {
        return if (value % 1.0 == 0.0) {
            "${value.toInt()}g"
        } else {
            "${String.format("%.1f", value)}g"
        }
    }

    private fun showDeleteConfirmationDialog(entry: FoodEntry) {
        AlertDialog.Builder(this)
            .setTitle("Delete Food Entry")
            .setMessage("Are you sure you want to delete '${entry.foodName}'?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    database.foodEntryDao().delete(entry)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "Entry deleted", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
