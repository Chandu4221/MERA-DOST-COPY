package com.meradost.ui.root.adapters.syncContactsAdapter

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.meradost.ui.utils.diffUtil.Identifiable
import java.util.UUID

@Entity(tableName = "sync_contact_item")
data class SyncContactItem(
    @PrimaryKey
    val phoneNumber: String,
    val name: String,
    override val id: String = UUID.randomUUID().toString(),
    val inviteStatus: String
) : Identifiable