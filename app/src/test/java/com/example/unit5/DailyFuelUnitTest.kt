package com.example.unit5

import com.example.unit5.data.FoodEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class DailyFuelUnitTest {

    @Test
    fun testCalorieTotalCalculation() {
        val entries = listOf(
            FoodEntry(id = 1, foodName = "Oatmeal", calories = 300, protein = 10.0, carbohydrates = 50.0, fat = 5.0, mealType = "Breakfast", date = 1000L),
            FoodEntry(id = 2, foodName = "Chicken Salad", calories = 450, protein = 40.0, carbohydrates = 20.0, fat = 15.0, mealType = "Lunch", date = 2000L),
            FoodEntry(id = 3, foodName = "Apple", calories = 95, protein = 0.5, carbohydrates = 25.0, fat = 0.3, mealType = "Snack", date = 3000L)
        )

        val totalCalories = entries.sumOf { it.calories }
        val totalProtein = entries.sumOf { it.protein }
        val totalCarbs = entries.sumOf { it.carbohydrates }
        val totalFat = entries.sumOf { it.fat }

        assertEquals(845, totalCalories)
        assertEquals(50.5, totalProtein, 0.01)
        assertEquals(95.0, totalCarbs, 0.01)
        assertEquals(20.3, totalFat, 0.01)
    }

    @Test
    fun testDailyAveragesCalculation() {
        val entriesDay1 = listOf(
            FoodEntry(id = 1, foodName = "Eggs", calories = 200, protein = 12.0, carbohydrates = 2.0, fat = 14.0, mealType = "Breakfast", date = 100000L),
            FoodEntry(id = 2, foodName = "Steak", calories = 600, protein = 50.0, carbohydrates = 0.0, fat = 40.0, mealType = "Dinner", date = 105000L)
        )
        val entriesDay2 = listOf(
            FoodEntry(id = 3, foodName = "Smoothie", calories = 400, protein = 20.0, carbohydrates = 60.0, fat = 5.0, mealType = "Breakfast", date = 200000L)
        )

        val allEntries = entriesDay1 + entriesDay2
        val dayCount = 2

        val avgCalories = allEntries.sumOf { it.calories } / dayCount
        val avgProtein = allEntries.sumOf { it.protein } / dayCount

        assertEquals(600, avgCalories)
        assertEquals(41.0, avgProtein, 0.01)
    }
}
