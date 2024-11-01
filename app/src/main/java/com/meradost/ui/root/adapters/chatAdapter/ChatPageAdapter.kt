package com.meradost.ui.root.adapters.chatAdapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.meradost.ui.root.fragments.ChatListFragment

// DISPLAY CHATS FROM FRIENDS AND OTHERS
class ChatPageAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int {
        return 2
    }

    override fun createFragment(position: Int): Fragment {
        val fragment = when (position) {
            0 -> ChatListFragment.newInstance(ChatListFragment.Companion.ChatType.FRIENDS)
            1 -> ChatListFragment.newInstance(ChatListFragment.Companion.ChatType.OTHERS)
            else -> throw IllegalStateException("Unexpected Chat Type $position")
        }
        return fragment
    }
}