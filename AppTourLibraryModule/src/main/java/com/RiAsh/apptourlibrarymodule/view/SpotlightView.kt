package com.RiAsh.apptourlibrarymodule.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.RiAsh.apptourlibrarymodule.animation.RectFEvaluator
import com.RiAsh.apptourlibrarymodule.models.HighlightShape

class SpotlightView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    // Background dim overlay
    private val overlayPaint = Paint().apply {
        color = 0xB3000000.toInt()
    }

    private val clearPaint = Paint().apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        isAntiAlias = true
    }

    private val strokePaint = Paint().apply {
        color = Color.GRAY  // Set your stroke color
        strokeWidth = 2f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }

    // Margin around the spotlight (default 16dp)
    private val spotlightMargin = 2f * context.resources.displayMetrics.density

    // Target view location and shape
    private var targetRect: RectF? = null
    var shape: HighlightShape = HighlightShape.CIRCLE
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Use layer to support CLEAR mode
        val sc = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)

        // Draw overlay
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)

        targetRect?.let {
            when (shape) {
                HighlightShape.CIRCLE -> {
                    val radius = maxOf(it.width(), it.height()) / 2f + spotlightMargin
                    val cx = it.centerX()
                    val cy = it.centerY()

                    // 1. Transparent cutout
                    canvas.drawCircle(cx, cy, radius, clearPaint)

                    // 2. Stroke around cutout
                    canvas.drawCircle(cx, cy, radius, strokePaint)
                }

                HighlightShape.RECTANGLE -> {
                    val cornerRadius = 24f
                    val adjustedRect = RectF(
                        it.left - spotlightMargin,
                        it.top - spotlightMargin,
                        it.right + spotlightMargin,
                        it.bottom + spotlightMargin
                    )

                    // Transparent hole
                    canvas.drawRoundRect(adjustedRect, cornerRadius, cornerRadius, clearPaint)

                    // Stroke outline
                    canvas.drawRoundRect(adjustedRect, cornerRadius, cornerRadius, strokePaint)
                }
            }
        }

        canvas.restoreToCount(sc)
    }

    fun animateToTarget(newRect: RectF, newShape: HighlightShape, duration: Long = 500) {
        val startRect = RectF(targetRect ?: newRect)

        val animator = ValueAnimator.ofObject(RectFEvaluator(), startRect, newRect).apply {
            this.duration = duration
            interpolator = android.view.animation.AccelerateDecelerateInterpolator()
            addUpdateListener { animation ->
                targetRect = animation.animatedValue as RectF
                shape = newShape
                invalidate()
            }
        }

        animator.start()
    }


}
