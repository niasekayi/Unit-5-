package com.example.unit5.ui

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.unit5.R
import com.example.unit5.data.AppDatabase
import com.example.unit5.data.FoodEntry
import com.example.unit5.databinding.ActivityAddFoodBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class AddFoodActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddFoodBinding
    private val database by lazy { AppDatabase.getDatabase(this) }
    private var selectedPhotoUriString: String? = null

    // Photo Picker Contract
    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val persistentUri = saveImageToInternalStorage(uri)
            if (persistentUri != null) {
                selectedPhotoUriString = persistentUri
                binding.ivSelectedPhoto.setImageURI(Uri.parse(persistentUri))
                binding.cardPhotoPreview.visibility = View.VISIBLE
                binding.btnRemovePhoto.visibility = View.VISIBLE
                binding.btnSelectPhoto.text = "Change Photo"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddFoodBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Default category selection
        binding.toggleMealCategory.check(R.id.btnBreakfast)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnCancel.setOnClickListener { finish() }

        binding.btnSelectPhoto.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.btnRemovePhoto.setOnClickListener {
            selectedPhotoUriString = null
            binding.ivSelectedPhoto.setImageDrawable(null)
            binding.cardPhotoPreview.visibility = View.GONE
            binding.btnRemovePhoto.visibility = View.GONE
            binding.btnSelectPhoto.text = "Select Photo"
        }

        binding.btnSave.setOnClickListener {
            saveFoodEntry()
        }
    }

    private fun saveFoodEntry() {
        val foodName = binding.etFoodName.text.toString().trim()
        val caloriesStr = binding.etCalories.text.toString().trim()
        val proteinStr = binding.etProtein.text.toString().trim()
        val carbsStr = binding.etCarbs.text.toString().trim()
        val fatStr = binding.etFat.text.toString().trim()

        // Validation
        var isValid = true

        if (foodName.isEmpty()) {
            binding.tilFoodName.error = "Please enter a food name"
            isValid = false
        } else {
            binding.tilFoodName.error = null
        }

        val calories = caloriesStr.toIntOrNull()
        if (calories == null || calories <= 0) {
            binding.tilCalories.error = "Please enter valid calories"
            isValid = false
        } else {
            binding.tilCalories.error = null
        }

        if (!isValid) return

        val protein = proteinStr.toDoubleOrNull() ?: 0.0
        val carbs = carbsStr.toDoubleOrNull() ?: 0.0
        val fat = fatStr.toDoubleOrNull() ?: 0.0

        val mealType = when (binding.toggleMealCategory.checkedButtonId) {
            R.id.btnBreakfast -> "Breakfast"
            R.id.btnLunch -> "Lunch"
            R.id.btnDinner -> "Dinner"
            R.id.btnSnack -> "Snack"
            else -> "Breakfast"
        }

        val entry = FoodEntry(
            foodName = foodName,
            calories = calories!!,
            protein = protein,
            carbohydrates = carbs,
            fat = fat,
            mealType = mealType,
            date = System.currentTimeMillis(),
            photoUri = selectedPhotoUriString
        )

        lifecycleScope.launch(Dispatchers.IO) {
            database.foodEntryDao().insert(entry)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@AddFoodActivity, "Food entry saved!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val photosDir = File(filesDir, "food_photos")
            if (!photosDir.exists()) {
                photosDir.mkdirs()
            }
            val photoFile = File(photosDir, "photo_${System.currentTimeMillis()}.jpg")
            contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(photoFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            Uri.fromFile(photoFile).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
