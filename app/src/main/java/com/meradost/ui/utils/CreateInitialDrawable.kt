package com.meradost.ui.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import kotlin.random.Random

fun createInitialsDrawable(context: Context, initials: String): Drawable {
    val textSize = 48f
    val width = 100
    val height = 100
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint()
    paint.color = Color.WHITE // Text color
    paint.textSize = textSize
    paint.isAntiAlias = true
    paint.textAlign = Paint.Align.CENTER

    // Draw background circle
    val backgroundPaint = Paint().apply {
        color = getRandomColor()
    }
    canvas.drawCircle(width / 2f, height / 2f, width / 2f, backgroundPaint)

    // Draw text
    val bounds = Rect()
    paint.getTextBounds(initials, 0, initials.length, bounds)
    val x = width / 2f
    val y = height / 2f - bounds.exactCenterY()
    canvas.drawText(initials, x, y, paint)

    return BitmapDrawable(context.resources, bitmap)
}

fun getRandomColor(): Int {
    val random = Random(System.currentTimeMillis())
    return Color.rgb(
        random.nextInt(256),
        random.nextInt(256),
        random.nextInt(256)
    )
}