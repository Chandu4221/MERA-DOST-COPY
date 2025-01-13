package com.meradost.di.libs.database

import android.content.Context
import androidx.room.Room
import com.meradost.libs.database.MeraDostDatabase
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
            name = "mera_dost_database"
        ).build()
    }

    // PROVIDES THE SYNC CONTACTS DAO
    @Provides
    @Singleton
    fun provideSyncContactsDao(
        meraDostDatabase: MeraDostDatabase
    ) = meraDostDatabase.syncContactDao()

}