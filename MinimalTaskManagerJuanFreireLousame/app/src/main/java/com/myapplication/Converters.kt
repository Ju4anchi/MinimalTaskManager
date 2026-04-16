package com.myapplication

import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromLocalDate(value: String?): LocalDate? =
        value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun localDateToString(date: LocalDate?): String? =
        date?.toString()

    @TypeConverter
    fun fromCategory(value: String?): Category? =
        value?.let { Category.valueOf(it) }

    @TypeConverter
    fun categoryToString(category: Category?): String? =
        category?.name
}
