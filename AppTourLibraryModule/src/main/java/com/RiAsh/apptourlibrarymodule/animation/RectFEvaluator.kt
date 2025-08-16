package com.RiAsh.apptourlibrarymodule.animation

import android.graphics.RectF

class RectFEvaluator : android.animation.TypeEvaluator<RectF> {
    override fun evaluate(fraction: Float, startValue: RectF, endValue: RectF): RectF {
        return RectF(
            startValue.left + (endValue.left - startValue.left) * fraction,
            startValue.top + (endValue.top - startValue.top) * fraction,
            startValue.right + (endValue.right - startValue.right) * fraction,
            startValue.bottom + (endValue.bottom - startValue.bottom) * fraction
        )
    }
}
