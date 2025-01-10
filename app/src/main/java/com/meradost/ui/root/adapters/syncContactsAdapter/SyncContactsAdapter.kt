package com.meradost.ui.root.adapters.syncContactsAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.SyncContactItemBinding
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class SyncContactsAdapter(private var items: List<SyncContactItem>) :
    RecyclerView.Adapter<SyncContactsAdapter.SyncContactsViewHolder>() {
    inner class SyncContactsViewHolder(val binding: SyncContactItemBinding) :
        RecyclerView.ViewHolder(binding.root)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SyncContactsViewHolder {
        val binding =
            SyncContactItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SyncContactsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SyncContactsViewHolder, position: Int) {
        val syncContactItem = items[position]
        // SET PHONE NUMBER
        holder.binding.userName.text = syncContactItem.phoneNumber
        // SET INVITE STATUS
        holder.binding.inviteStatus.text = syncContactItem.inviteStatus
    }

    override fun getItemCount(): Int {
        return items.size
    }

    // UPDATE
    fun update(newItems: List<SyncContactItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}