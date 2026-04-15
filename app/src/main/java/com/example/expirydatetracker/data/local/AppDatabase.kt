package com.example.expirydatetracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [ProductEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(ProductConverter::class)
abstract class AppDatabase: RoomDatabase() {

    abstract fun productDao(): ProductDao

}