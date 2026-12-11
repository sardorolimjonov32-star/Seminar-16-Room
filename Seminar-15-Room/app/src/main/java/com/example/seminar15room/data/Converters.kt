package com.example.seminar15room.data

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class StringList(val values: List<String>)

class Converters {
    @TypeConverter fun instantToLong(value: Instant?): Long? = value?.toEpochMilli()
    @TypeConverter fun longToInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)

    @TypeConverter fun tagsToJson(value: List<String>?): String? =
        value?.let { Json.encodeToString(StringList(it)) }

    @TypeConverter fun jsonToTags(value: String?): List<String>? =
        value?.let { Json.decodeFromString<StringList>(it).values }

    @TypeConverter fun priorityToString(value: Priority?): String? = value?.name
    @TypeConverter fun stringToPriority(value: String?): Priority? =
        value?.let { Priority.valueOf(it) }
}
