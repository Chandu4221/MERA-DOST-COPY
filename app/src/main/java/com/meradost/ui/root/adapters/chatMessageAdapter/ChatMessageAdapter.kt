package com.meradost.ui.root.adapters.chatMessageAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.data.firebaseModels.ChatFB
import com.meradost.databinding.ChatMsgItemLeftBinding
import com.meradost.databinding.ChatMsgItemRightBinding
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class ChatMessageAdapter(
    private var items: List<ChatFB>,
    private val currentLoggedInUserId: String
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_MESSAGE_LEFT = 0
        private const val VIEW_TYPE_MESSAGE_RIGHT = 1
    }

    // RIGHT MESSAGE VIEW HOLDER
    inner class MessageRightViewHolder(private val binding: ChatMsgItemRightBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(chatItem: ChatFB) {
            binding.userMsg.text = chatItem.message
        }
    }

    // LEFT MESSAGE VIEW HOLDER
    inner class MessageLeftViewHolder(private val binding: ChatMsgItemLeftBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(chatItem: ChatFB) {
            binding.userMsg.text = chatItem.message
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (items[position].sender == currentLoggedInUserId) VIEW_TYPE_MESSAGE_RIGHT else VIEW_TYPE_MESSAGE_LEFT
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_MESSAGE_RIGHT) {
            val binding =
                ChatMsgItemRightBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            MessageRightViewHolder(binding)
        } else {
            val binding =
                ChatMsgItemLeftBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            MessageLeftViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder.itemViewType == VIEW_TYPE_MESSAGE_RIGHT) {
            (holder as MessageRightViewHolder).bind(chatItem = item)
        } else {
            (holder as MessageLeftViewHolder).bind(chatItem = item)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun update(newItems: List<ChatFB>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}