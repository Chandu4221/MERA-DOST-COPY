package com.meradost.ui.root.adapters.syncContactsAdapter

import com.meradost.ui.utils.diffUtil.Identifiable
import java.util.UUID

data class SyncContactItem(
    val phoneNumber: String,
    val inviteStatus: String
) : Identifiable {
    override val id: String
        get() = UUID.randomUUID().toString()
}