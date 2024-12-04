package com.meradost.ui.utils

import android.content.Context
import android.util.TypedValue

fun getMaterialColor(context: Context, attribute: Int): Int {
    val typedValue =
        TypedValue()
    context.theme.resolveAttribute(attribute, typedValue, true)
    return typedValue.data
}