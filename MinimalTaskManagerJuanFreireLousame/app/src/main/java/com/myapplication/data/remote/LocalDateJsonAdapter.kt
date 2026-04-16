package com.myapplication.data.remote

import com.squareup.moshi.FromJson
import com.squareup.moshi.ToJson
import java.time.LocalDate

//

class LocalDateJsonAdapter {

    @ToJson
    fun toJson(date: LocalDate): String {
        return date.toString() // yyyy-MM-dd
    }

    @FromJson
    fun fromJson(value: String): LocalDate {
        return LocalDate.parse(value)
    }
}
