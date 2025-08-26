package com.android.musium.database

import androidx.room.TypeConverter
import com.android.musium.model.wallpaper.Src
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    @TypeConverter
    fun fromSrc(src: Src): String {
        return Gson().toJson(src)
    }

    @TypeConverter
    fun toSrc(srcString: String): Src {
        val type = object : TypeToken<Src>() {}.type
        return Gson().fromJson(srcString, type)
    }
}