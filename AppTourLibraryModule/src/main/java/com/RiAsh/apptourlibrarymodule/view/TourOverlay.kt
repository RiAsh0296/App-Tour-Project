package com.RiAsh.apptourlibrarymodule.view

import android.app.Activity
import android.graphics.RectF
import android.view.*
import android.widget.FrameLayout
import androidx.core.view.doOnLayout
import com.RiAsh.apptourlibrarymodule.models.TourStep

class TourOverlay(private val activity: Activity, private val steps: List<TourStep>) {

    private var currentIndex = 0
    private lateinit var overlayView: SpotlightView
    private lateinit var container: FrameLayout

    fun show() {
        container = FrameLayout(activity).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        overlayView = SpotlightView(activity)
        container.addView(overlayView)
        activity.addContentView(
            container,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )

        showStep()
    }

    private fun showStep() {
        if (currentIndex >= steps.size) {
            (container.parent as? ViewGroup)?.removeView(container)
            return
        }

        val step = steps[currentIndex]
        step.view.doOnLayout {
            val loc = IntArray(2)
            step.view.getLocationOnScreen(loc)

            val rect = RectF(
                loc[0].toFloat(),
                loc[1].toFloat(),
                loc[0] + step.view.width.toFloat(),
                loc[1] + step.view.height.toFloat()
            )

            overlayView.animateToTarget(rect, step.shape)
            overlayView.shape = step.shape
            overlayView.invalidate()


            // Animate spotlight fade-in
            overlayView.animate()
                .alpha(1f)
                .setDuration(150)
                .start()

            TooltipPopup(
                activity,
                step.view,
                step.title,
                step.description,
                "${currentIndex + 1}/${steps.size}",
                onPrevious = {
                    if (currentIndex > 0) {
                        currentIndex--
                        showStep()
                    }
                },
                onNext = { currentIndex++; showStep() },
                onEnd = { (container.parent as? ViewGroup)?.removeView(container) }
            ).show()
        }
    }
}
