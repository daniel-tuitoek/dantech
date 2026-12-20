package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SkuEntity::class, CartItemEntity::class, ServiceOrderEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DantechDatabase : RoomDatabase() {
    abstract fun dantechDao(): DantechDao

    companion object {
        @Volatile
        private var INSTANCE: DantechDatabase? = null

        fun getInstance(context: Context): DantechDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DantechDatabase::class.java,
                    "dantech_electrical.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
