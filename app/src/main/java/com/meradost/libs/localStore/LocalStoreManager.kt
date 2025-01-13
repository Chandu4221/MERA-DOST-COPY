package com.meradost.libs.localStore

import com.meradost.ui.root.adapters.syncContactsAdapter.SyncContactItem
import kotlinx.coroutines.flow.Flow

interface LocalStoreManager {
    // UPDATE ALL SYNC CONTACTS
    suspend fun updateAllSyncContacts(syncContactItems: List<SyncContactItem>)

    // UPDATE SYNC CONTACT ITEM
    suspend fun updateSyncContactItem(syncContactItem: SyncContactItem)

    // GET ALL SYNC CONTACTS AS FLOW
    fun getAllSyncContactsAsFlow(): Flow<List<SyncContactItem>>
}