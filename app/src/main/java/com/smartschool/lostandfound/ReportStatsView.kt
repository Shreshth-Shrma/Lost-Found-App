


package com.smartschool.lostandfound

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

class ReportStatsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var lostCount = 0
    private var foundCount = 0

    private val lostColor = android.graphics.Color.rgb(229, 57, 53)
    private val foundColor = android.graphics.Color.rgb(67, 160, 71)
    private val darkColor = android.graphics.Color.DKGRAY
    private val lightColor = android.graphics.Color.LTGRAY

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Convert dp to pixels
    private fun dp(value: Float): Float {
        return value * resources.displayMetrics.density
    }

    fun setReportCounts(lost: Int, found: Int) {
        lostCount = lost.coerceAtLeast(0)
        foundCount = found.coerceAtLeast(0)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val total = lostCount + foundCount
        val centerX = width / 2f

        // =====================================
        // TITLE
        // =====================================

        paint.style = Paint.Style.FILL
        paint.color = darkColor
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = dp(22f)

        canvas.drawText(
            "All Reports",
            centerX,
            dp(28f),
            paint
        )

        paint.typeface = Typeface.DEFAULT
        paint.textSize = dp(13f)

        canvas.drawText(
            "Total reports in the system",
            centerX,
            dp(49f),
            paint
        )

        // =====================================
        // CHART DIMENSIONS
        // =====================================

        val chartCenterX = centerX

        val chartCenterY = height * 0.61f

        val radius = minOf(
            dp(72f),
            width * 0.21f
        )

        val rect = RectF(
            chartCenterX - radius,
            chartCenterY - radius,
            chartCenterX + radius,
            chartCenterY + radius
        )

        // =====================================
        // BACKGROUND RING
        // =====================================

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(22f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = lightColor

        canvas.drawArc(
            rect,
            -90f,
            360f,
            false,
            paint
        )

        // =====================================
        // LOST / FOUND RING
        // =====================================

        if (total > 0) {

            val lostAngle =
                (lostCount.toFloat() / total.toFloat()) * 360f

            val foundAngle =
                (foundCount.toFloat() / total.toFloat()) * 360f

            // Lost
            if (lostCount > 0) {
                paint.color = lostColor

                canvas.drawArc(
                    rect,
                    -90f,
                    lostAngle,
                    false,
                    paint
                )
            }

            // Found
            if (foundCount > 0) {
                paint.color = foundColor

                canvas.drawArc(
                    rect,
                    -90f + lostAngle,
                    foundAngle,
                    false,
                    paint
                )
            }
        }

        // =====================================
        // CENTER TOTAL
        // =====================================

        paint.style = Paint.Style.FILL
        paint.color = darkColor
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = dp(30f)

        canvas.drawText(
            total.toString(),
            chartCenterX,
            chartCenterY + dp(6f),
            paint
        )

        paint.typeface = Typeface.DEFAULT
        paint.textSize = dp(12f)

        canvas.drawText(
            "Total Reports",
            chartCenterX,
            chartCenterY + dp(27f),
            paint
        )

        // =====================================
        // LOST COUNT - LEFT
        // =====================================

        paint.color = lostColor

        canvas.drawCircle(
            dp(24f),
            chartCenterY - dp(12f),
            dp(6f),
            paint
        )

        paint.color = darkColor
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textSize = dp(20f)
        paint.textAlign = Paint.Align.LEFT

        canvas.drawText(
            lostCount.toString(),
            dp(38f),
            chartCenterY - dp(7f),
            paint
        )

        paint.typeface = Typeface.DEFAULT
        paint.textSize = dp(12f)

        canvas.drawText(
            "Lost",
            dp(38f),
            chartCenterY + dp(14f),
            paint
        )

        // =====================================
        // FOUND COUNT - RIGHT
        // =====================================

        paint.color = foundColor

        canvas.drawCircle(
            width - dp(24f),
            chartCenterY - dp(12f),
            dp(6f),
            paint
        )

        paint.color = darkColor
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textSize = dp(20f)
        paint.textAlign = Paint.Align.RIGHT

        canvas.drawText(
            foundCount.toString(),
            width - dp(38f),
            chartCenterY - dp(7f),
            paint
        )

        paint.typeface = Typeface.DEFAULT
        paint.textSize = dp(12f)

        canvas.drawText(
            "Found",
            width - dp(38f),
            chartCenterY + dp(14f),
            paint
        )

        // =====================================
        // BOTTOM LABEL
        // =====================================

        paint.color = darkColor
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = dp(14f)

        canvas.drawText(
            "All Users",
            centerX,
            height - dp(8f),
            paint
        )
    }
}