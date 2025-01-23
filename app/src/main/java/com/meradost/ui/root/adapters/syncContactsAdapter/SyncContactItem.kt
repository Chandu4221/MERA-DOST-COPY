package com.meradost.ui.root.adapters.syncContactsAdapter

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.meradost.libs.database.DatabaseConstants
import com.meradost.ui.utils.diffUtil.Identifiable
import java.util.UUID

@Entity(tableName = DatabaseConstants.SYNC_CONTACT_TABLE_NAME)
data class SyncContactItem(
    @PrimaryKey
    val phoneNumber: String,
    val name: String,
    override val id: String = UUID.randomUUID().toString(),
    val inviteStatus: String? = null,
    val contactUserImage: String? = null,
    val userId: String? = null
) : Identifiable