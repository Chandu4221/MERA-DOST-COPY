package com.meradost.libs.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.meradost.ui.root.adapters.syncContactsAdapter.SyncContactItem
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncContactsDao {
    // UPSERT SYNC CONTACT
    @Upsert
    suspend fun upsertSyncContact(syncContactItem: SyncContactItem)

    // UPSERT ALL SYNC CONTACTS
    @Upsert
    suspend fun upsertAllSyncContacts(syncContactItems: List<SyncContactItem>)

    // GET ALL CONTACTS AS FLOW
    @Query("SELECT * FROM sync_contact_item")
    fun getAllSyncContactsAsFlow(): Flow<List<SyncContactItem>>

}