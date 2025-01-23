package com.meradost.libs.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.meradost.ui.root.adapters.syncContactsAdapter.SyncContactItem

@Database(
    version = 3,
    entities = [SyncContactItem::class]
)
abstract class MeraDostDatabase : RoomDatabase() {
    abstract fun syncContactDao(): SyncContactsDao
}