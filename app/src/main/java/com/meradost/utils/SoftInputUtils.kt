package com.meradost.utils

import android.app.Activity
import android.view.WindowManager

object SoftInputUtils {
    fun setAdjustPan(activity: Activity) {
        activity.window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
    }

    fun setAdjustResize(activity: Activity) {
        activity.window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }
}