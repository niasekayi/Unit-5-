package com.example.unit5.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodEntryDao {

    @Insert
    fun insert(foodEntry: FoodEntry): Long

    @Update
    fun update(foodEntry: FoodEntry)

    @Delete
    fun delete(foodEntry: FoodEntry)

    @Query("SELECT * FROM food_entries ORDER BY date DESC")
    fun getAllEntries(): Flow<List<FoodEntry>>

    @Query("SELECT * FROM food_entries WHERE date >= :startTime AND date <= :endTime ORDER BY date DESC")
    fun getEntriesForDateRange(startTime: Long, endTime: Long): Flow<List<FoodEntry>>

    @Query("SELECT * FROM food_entries WHERE date >= :startTime AND date <= :endTime ORDER BY date DESC")
    fun getEntriesForDateRangeList(startTime: Long, endTime: Long): List<FoodEntry>

    @Query("SELECT * FROM food_entries ORDER BY date DESC")
    fun getAllEntriesList(): List<FoodEntry>

    @Query("DELETE FROM food_entries WHERE id = :id")
    fun deleteById(id: Int)
}
