package com.RiAsh.apptourlibrarymodule.view

import android.app.Activity
import android.view.*
import android.widget.PopupWindow
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.RiAsh.apptourlibrarymodule.databinding.TooltipLayoutBinding

class TooltipPopup(
    private val activity: Activity,
    private val anchorView: View,
    private val title: String,
    private val description: String,
    private val progressText: String,
    private val onPrevious: () -> Unit,
    private val onNext: () -> Unit,
    private val onEnd: () -> Unit
) {

    fun show() {
        val inflater = LayoutInflater.from(activity)
        val binding = TooltipLayoutBinding.inflate(inflater)

        val popup = PopupWindow(
            binding.root,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            false
        )

        // Set texts
        binding.title.text = title
        binding.description.text = description
        binding.progress.text = progressText

        // Extract step info from progressText like "2/3"
        val stepParts = progressText.split("/")
        val currentStep = stepParts.getOrNull(0)?.toIntOrNull() ?: 1
        val totalSteps = stepParts.getOrNull(1)?.toIntOrNull() ?: 1

        // Show previous button only if current step > 1
        binding.previous.visibility = if (currentStep > 1) View.VISIBLE else View.INVISIBLE

        // If current step is last, change "Next" to "Done"
        binding.nextButton.text = if (currentStep == totalSteps) "Done" else "Next >"

        // Get anchor position
        val location = IntArray(2)
        anchorView.getLocationOnScreen(location)
        val anchorX = location[0]
        val anchorY = location[1]
        val anchorWidth = anchorView.width
        val anchorHeight = anchorView.height
        val anchorCenterX = anchorX + anchorWidth / 2

        val rootView = activity.window.decorView
        val insets = ViewCompat.getRootWindowInsets(rootView)
        val systemBars = insets?.getInsets(WindowInsetsCompat.Type.systemBars())
        val screenHeight = activity.resources.displayMetrics.heightPixels - ((systemBars?.top ?: 0) + (systemBars?.bottom ?: 0))
        val screenWidth = activity.resources.displayMetrics.widthPixels

        // Measure tooltip dimensions
        binding.root.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val tooltipWidth = binding.root.measuredWidth
        val tooltipHeight = binding.root.measuredHeight

        val showAbove = (anchorY + anchorHeight + tooltipHeight) > screenHeight

        // Show triangle accordingly
        binding.triangleTop.visibility = if (showAbove) View.GONE else View.VISIBLE
        binding.triangleBottom.visibility = if (showAbove) View.VISIBLE else View.GONE

        val triangleView = if (showAbove) binding.triangleBottom else binding.triangleTop

        val marginHorizontal = (16 * activity.resources.displayMetrics.density).toInt()

        // Calculate popup position
        val popupX = (anchorCenterX - tooltipWidth / 2).coerceIn(marginHorizontal, screenWidth - tooltipWidth - marginHorizontal)
        val spacing = (12 * activity.resources.displayMetrics.density).toInt() // 12dp spacing
        val popupY = if (showAbove) {
            anchorY - tooltipHeight
            anchorY - tooltipHeight - spacing
        } else {
            anchorY + anchorHeight + spacing
        }

        triangleView.post {
            val triangleLocation = IntArray(2)
            triangleView.getLocationOnScreen(triangleLocation)
            val triangleWidth = triangleView.width

            val currentCenter = popupX + triangleView.left + triangleWidth / 2

            val offset = anchorCenterX - currentCenter
            triangleView.translationX = offset.toFloat()
        }

        // Call this after triangleView.post { ... }
        animateTooltipEntry(binding.root, showAbove)

        binding.nextButton.setOnClickListener {
            popup.dismiss()
            if (currentStep == totalSteps) {
                onEnd()
            } else {
                onNext()
            }
        }

        binding.endTour.setOnClickListener {
            popup.dismiss()
            onEnd()
        }

        binding.previous.setOnClickListener {
            popup.dismiss()
            onPrevious()
        }

        // Show popup
        popup.isFocusable = false
        popup.isOutsideTouchable = false
        popup.showAtLocation(anchorView, Gravity.NO_GRAVITY, popupX, popupY)

    }

    private fun animateTooltipEntry(view: View, showAbove: Boolean) {
        val slideOffset = if (showAbove) 6f else -6f

        view.apply {
            alpha = 0f
            scaleX = 0.97f
            scaleY = 0.97f
            translationY = slideOffset
        }

        view.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .translationY(0f)
            .setDuration(320)
            .setInterpolator(android.view.animation.AccelerateDecelerateInterpolator())
            .start()
    }

}
