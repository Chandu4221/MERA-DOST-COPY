package com.meradost.libs.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.meradost.libs.database.DatabaseConstants

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE ${DatabaseConstants.SYNC_CONTACT_TABLE_NAME} ADD COLUMN userId TEXT")
    }
}