package com.meradost.ui.utils

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

/**
 * UTILITY CLASS TO ADD SPACING BETWEEN THE RECYCLER VIEW ITEMS
 * @param spacing :- The spacing between the items
 */

class SpaceItemDecoration(
    private val spacing: Int = 0,
    private val horizontalPadding: Int = 0
) : RecyclerView.ItemDecoration() {
    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        val itemCount = state.itemCount

        outRect.left = spacing
        outRect.right = spacing
        outRect.top = spacing
        outRect.bottom = spacing

        // ADD EXTRA SPACING FOR FIRST ITEM
        if (position == 0 && horizontalPadding != 0) {
            outRect.left += horizontalPadding
        }
        // ADD EXTRA SPACING FOR LAST ITEM
        if (position == itemCount - 1 && horizontalPadding != 0) {
            outRect.right += horizontalPadding
        }
    }
}