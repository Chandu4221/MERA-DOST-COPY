package com.meradost.ui.utils

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

fun scrollToBottomWithOffset(
    recyclerView: RecyclerView,
    adapter: RecyclerView.Adapter<*>,
    offset: Int
) {
    val itemCount = adapter.itemCount
    if (itemCount > 0) {
        (recyclerView.layoutManager as LinearLayoutManager).scrollToPositionWithOffset(
            itemCount - 1,
            offset
        )
    }
}

infix fun Int.percentOf(value: Int): Int {
    return if (this == 0) 0
    else ((this.toDouble() / 100) * value).toInt()
}
