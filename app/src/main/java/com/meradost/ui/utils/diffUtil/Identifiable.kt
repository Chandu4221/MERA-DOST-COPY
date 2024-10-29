package com.meradost.ui.utils.diffUtil

/**
 * INTERFACE SHOULD BE IMPLEMENTED BY EVERY ADAPTER ITEM
 * USED IN ADAPTER DIFF UTIL
 * @see AdapterDiffUtilCallback - GENERIC DIFF UTIL CALLBACK
 * */
interface Identifiable {
    val id: String
}