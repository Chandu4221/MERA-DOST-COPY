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
