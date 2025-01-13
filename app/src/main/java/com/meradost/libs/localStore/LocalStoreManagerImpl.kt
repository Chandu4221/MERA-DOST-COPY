package com.meradost.libs.localStore

import com.meradost.libs.database.SyncContactsDao
import com.meradost.ui.root.adapters.syncContactsAdapter.SyncContactItem
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LocalStoreManagerImpl @Inject constructor(
    private val syncContactsDao: SyncContactsDao
) : LocalStoreManager {
    override suspend fun updateAllSyncContacts(syncContactItems: List<SyncContactItem>) {
        syncContactsDao.upsertAllSyncContacts(syncContactItems = syncContactItems)
    }

    override suspend fun updateSyncContactItem(syncContactItem: SyncContactItem) {
        syncContactsDao.upsertSyncContact(syncContactItem = syncContactItem)
    }

    override fun getAllSyncContactsAsFlow(): Flow<List<SyncContactItem>> {
        return syncContactsDao.getAllSyncContactsAsFlow()
    }
}