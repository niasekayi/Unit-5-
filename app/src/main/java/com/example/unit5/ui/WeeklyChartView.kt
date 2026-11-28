package com.example.unit5.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.unit5.R

data class DailyCalorieData(
    val dayLabel: String,
    val calories: Int
)

class WeeklyChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var chartData: List<DailyCalorieData> = emptyList()
    private val calorieGoal = 2000

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.sage_green)
    }

    private val goalLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = ContextCompat.getColor(context, R.color.muted_orange)
        pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
    }

    private val goalTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.muted_orange)
        textSize = 28f
        isFakeBoldText = true
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.charcoal)
        textSize = 30f
        textAlign = Paint.Align.CENTER
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.charcoal_secondary)
        textSize = 28f
        textAlign = Paint.Align.CENTER
    }

    fun setData(data: List<DailyCalorieData>) {
        this.chartData = data
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (chartData.isEmpty()) return

        val width = width.toFloat()
        val height = height.toFloat()

        val paddingLeft = 40f
        val paddingRight = 40f
        val paddingTop = 60f
        val paddingBottom = 60f

        val availableWidth = width - paddingLeft - paddingRight
        val availableHeight = height - paddingTop - paddingBottom

        val barCount = chartData.size
        val barWidth = (availableWidth / barCount) * 0.45f
        val step = availableWidth / barCount

        val maxVal = (chartData.maxOfOrNull { it.calories } ?: calorieGoal).coerceAtLeast(calorieGoal + 500)

        // Draw Goal Line
        val goalY = paddingTop + availableHeight * (1f - (calorieGoal.toFloat() / maxVal))
        canvas.drawLine(paddingLeft, goalY, width - paddingRight, goalY, goalLinePaint)
        canvas.drawText("Goal (${calorieGoal} kcal)", width - paddingRight, goalY - 10f, goalTextPaint)

        val barRect = RectF()

        for (i in chartData.indices) {
            val item = chartData[i]
            val centerX = paddingLeft + (i * step) + (step / 2f)
            val barLeft = centerX - (barWidth / 2f)
            val barRight = centerX + (barWidth / 2f)

            val barHeightFraction = (item.calories.toFloat() / maxVal).coerceIn(0f, 1f)
            val barTop = paddingTop + availableHeight * (1f - barHeightFraction)
            val barBottom = height - paddingBottom

            barRect.set(barLeft, barTop, barRight, barBottom)

            // Bar color logic
            if (item.calories > calorieGoal) {
                barPaint.color = ContextCompat.getColor(context, R.color.muted_orange)
            } else {
                barPaint.color = ContextCompat.getColor(context, R.color.sage_green)
            }

            // Draw rounded bar
            canvas.drawRoundRect(barRect, 12f, 12f, barPaint)

            // Draw calorie text above bar
            if (item.calories > 0) {
                canvas.drawText("${item.calories}", centerX, (barTop - 12f).coerceAtLeast(paddingTop / 2f), textPaint)
            }

            // Draw day label below bar
            canvas.drawText(item.dayLabel, centerX, height - 15f, labelPaint)
        }
    }
}
