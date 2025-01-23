package com.meradost.ui.root.adapters.syncContactsAdapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.BuildConfig
import com.meradost.databinding.SyncContactItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.createInitialsDrawable
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class SyncContactsAdapter(
    private var items: List<SyncContactItem>,
    private val imageLoader: ImageLoader,
    private val onInviteClick: (SyncContactItem) -> Unit = {},
    private val onMsgClick: (SyncContactItem) -> Unit = {}
) : RecyclerView.Adapter<SyncContactsAdapter.SyncContactsViewHolder>() {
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
        holder.binding.userName.text = syncContactItem.name
        // SET PHONE NUMBER
        holder.binding.phoneNumber.text = syncContactItem.phoneNumber
        // SET USER IMAGE
        if (syncContactItem.contactUserImage.isNullOrEmpty()) {
            val initials = syncContactItem.name.first().uppercaseChar().toString()
            val initialsDrawable =
                createInitialsDrawable(holder.binding.userImage.context, initials)
            holder.binding.userImage.setImageDrawable(initialsDrawable)
        } else {
            val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${syncContactItem.contactUserImage}"
            imageLoader.loadImage(imageUrl, holder.binding.userImage)
        }
        // SET INVITE STATUS
        if (syncContactItem.inviteStatus.isNullOrEmpty()) {
            // IF INVITE STATUS IS NULL THE USER IS PRESENT SHOW MSG BUTTON HIDE INVITE BTN
            holder.binding.inviteStatus.visibility = View.GONE
            holder.binding.msgBtn.visibility = View.VISIBLE
        } else {
            holder.binding.inviteStatus.visibility = View.VISIBLE
            holder.binding.msgBtn.visibility = View.GONE
        }

        // ON INVITE CLICK
        holder.binding.inviteStatus.setOnClickListener {
            onInviteClick(syncContactItem)
        }
        // ON MSG CLICK
        holder.binding.msgBtn.setOnClickListener {
            onMsgClick(syncContactItem)
        }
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