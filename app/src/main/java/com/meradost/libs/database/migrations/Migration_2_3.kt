package com.meradost.libs.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.meradost.libs.database.DatabaseConstants

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Since there is no specific SQL command to alter a column to be nullable,
        // you need to create a new table with the updated schema and copy the data.
        db.execSQL(
            """
            CREATE TABLE new_SyncContactItem (
                phoneNumber TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                id TEXT NOT NULL,
                inviteStatus TEXT,
                contactUserImage TEXT
            )
            """.trimIndent()
        )

        // Copy the data from the old table to the new table
        db.execSQL(
            """
            INSERT INTO new_SyncContactItem (phoneNumber, name, id, inviteStatus, contactUserImage)
            SELECT phoneNumber, name, id, inviteStatus, contactUserImage
            FROM ${DatabaseConstants.SYNC_CONTACT_TABLE_NAME}
            """
        )

        // Drop the old table
        db.execSQL("DROP TABLE ${DatabaseConstants.SYNC_CONTACT_TABLE_NAME}")

        // Rename the new table to the old table's name
        db.execSQL("ALTER TABLE new_SyncContactItem RENAME TO ${DatabaseConstants.SYNC_CONTACT_TABLE_NAME}")
    }
}
