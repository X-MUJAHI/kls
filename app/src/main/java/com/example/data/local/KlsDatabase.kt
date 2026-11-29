package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserEntity::class,
        InventoryEntity::class,
        LeadEntity::class,
        AllocationEntity::class,
        CustomFieldEntityRecord::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class KlsDatabase : RoomDatabase() {
    abstract fun klsDao(): KlsDao

    companion object {
        @Volatile
        private var INSTANCE: KlsDatabase? = null

        fun getInstance(context: Context): KlsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KlsDatabase::class.java,
                    "kls_mgm.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
