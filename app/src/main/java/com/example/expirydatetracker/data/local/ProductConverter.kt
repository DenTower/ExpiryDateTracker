package com.example.expirydatetracker.data.local

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.TypeConverter
import com.example.expirydatetracker.domain.model.ProductStatus
import java.time.LocalDate

class ProductConverter {

    @TypeConverter
    fun fromStatus(status: ProductStatus): String {
        return status.name
    }

    @TypeConverter
    fun toStatus(value: String): ProductStatus {
        return ProductStatus.valueOf(value)
    }

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? {
        return date?.toString()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @TypeConverter
    fun toLocalDate(date: String?): LocalDate? {
        return date?.let { LocalDate.parse(it) }
    }
}