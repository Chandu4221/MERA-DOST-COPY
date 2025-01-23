package com.meradost.libs.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.meradost.libs.database.DatabaseConstants

val MIGRATION_1_2: Migration = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE ${DatabaseConstants.SYNC_CONTACT_TABLE_NAME} ADD COLUMN contactUserImage TEXT")
    }
}
