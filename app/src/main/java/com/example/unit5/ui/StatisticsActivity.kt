package com.example.unit5.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.unit5.data.AppDatabase
import com.example.unit5.data.FoodEntry
import com.example.unit5.databinding.ActivityStatisticsBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class StatisticsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatisticsBinding
    private val database by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatisticsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        observeData()
    }

    private fun observeData() {
        lifecycleScope.launch {
            database.foodEntryDao().getAllEntries().collectLatest { entries ->
                calculateAveragesAndTrends(entries)
            }
        }
    }

    private fun calculateAveragesAndTrends(entries: List<FoodEntry>) {
        if (entries.isEmpty()) {
            binding.tvAvgCalories.text = "0 kcal"
            binding.tvAvgProtein.text = "0g"
            binding.tvAvgCarbs.text = "0g"
            binding.tvAvgFat.text = "0g"
            binding.tvTotalEntriesLogged.text = "Total entries logged: 0"
            binding.weeklyChartView.setData(getEmptyPast7Days())
            return
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        // Group entries by date string (e.g. 2026-02-23)
        val entriesByDay = entries.groupBy { dateFormat.format(Date(it.date)) }
        val dayCount = entriesByDay.size.coerceAtLeast(1)

        val totalCalories = entries.sumOf { it.calories }
        val totalProtein = entries.sumOf { it.protein }
        val totalCarbs = entries.sumOf { it.carbohydrates }
        val totalFat = entries.sumOf { it.fat }

        val avgCalories = totalCalories / dayCount
        val avgProtein = totalProtein / dayCount
        val avgCarbs = totalCarbs / dayCount
        val avgFat = totalFat / dayCount

        binding.tvAvgCalories.text = "$avgCalories kcal"
        binding.tvAvgProtein.text = formatMacro(avgProtein)
        binding.tvAvgCarbs.text = formatMacro(avgCarbs)
        binding.tvAvgFat.text = formatMacro(avgFat)
        binding.tvTotalEntriesLogged.text = "Total entries logged: ${entries.size} across $dayCount active day(s)"

        // Generate past 7 days trend data
        val past7DaysData = calculatePast7DaysTrend(entries)
        binding.weeklyChartView.setData(past7DaysData)
    }

    private fun calculatePast7DaysTrend(entries: List<FoodEntry>): List<DailyCalorieData> {
        val result = mutableListOf<DailyCalorieData>()
        val dayLabelFormat = SimpleDateFormat("EEE", Locale.getDefault())

        for (i in 6 downTo 0) {
            val calendar = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -i)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startOfDay = calendar.timeInMillis

            calendar.apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            val endOfDay = calendar.timeInMillis

            val dayLabel = dayLabelFormat.format(Date(startOfDay))
            val dayCalories = entries.filter { it.date in startOfDay..endOfDay }.sumOf { it.calories }

            result.add(DailyCalorieData(dayLabel, dayCalories))
        }

        return result
    }

    private fun getEmptyPast7Days(): List<DailyCalorieData> {
        val result = mutableListOf<DailyCalorieData>()
        val dayLabelFormat = SimpleDateFormat("EEE", Locale.getDefault())

        for (i in 6 downTo 0) {
            val calendar = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -i)
            }
            val dayLabel = dayLabelFormat.format(calendar.time)
            result.add(DailyCalorieData(dayLabel, 0))
        }
        return result
    }

    private fun formatMacro(value: Double): String {
        return if (value % 1.0 == 0.0) {
            "${value.toInt()}g"
        } else {
            "${String.format("%.1f", value)}g"
        }
    }
}
