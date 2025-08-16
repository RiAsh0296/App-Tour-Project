package com.RiAsh.apptourlibrarymodule.managers

import android.app.Activity
import android.view.View
import com.RiAsh.apptourlibrarymodule.models.HighlightShape
import com.RiAsh.apptourlibrarymodule.models.TourStep
import com.RiAsh.apptourlibrarymodule.view.TourOverlay

class AppTourManager private constructor(private val activity: Activity) {

    private val steps = mutableListOf<TourStep>()

    fun addStep(
        view: View,
        title: String,
        description: String,
        shape: HighlightShape = HighlightShape.CIRCLE
    ): AppTourManager {
        steps.add(TourStep(view, title, description, shape))
        return this
    }

    fun start() {
        if (steps.isNotEmpty()) {
            TourOverlay(activity, steps).show()
        }
    }

    companion object {
        fun with(activity: Activity): AppTourManager {
            return AppTourManager(activity)
        }
    }
}
