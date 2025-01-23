package com.meradost.di.libs.database

import android.content.Context
import androidx.room.Room
import com.meradost.libs.database.DatabaseConstants
import com.meradost.libs.database.MeraDostDatabase
import com.meradost.libs.database.migrations.MIGRATION_1_2
import com.meradost.libs.database.migrations.MIGRATION_2_3
import com.meradost.libs.database.migrations.MIGRATION_3_4
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@InstallIn(SingletonComponent::class)
@Module
object MeraDostDatabaseModule {

    // PROVIDES THE DATABASE INSTANCE
    @Provides
    @Singleton
    fun provideMeraDostDatabase(
        @ApplicationContext context: Context
    ): MeraDostDatabase {
        return Room.databaseBuilder(
            context = context,
            klass = MeraDostDatabase::class.java,
            name = DatabaseConstants.DATABASE_NAME
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build()
    }

    // PROVIDES THE SYNC CONTACTS DAO
    @Provides
    @Singleton
    fun provideSyncContactsDao(
        meraDostDatabase: MeraDostDatabase
    ) = meraDostDatabase.syncContactDao()

}