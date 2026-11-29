package cz.utb.meteodenik.data.local

import androidx.room.TypeConverter
import java.time.LocalDateTime

class Prevodniky {
    @TypeConverter
    fun zCasu(cas: LocalDateTime?): String? = cas?.toString()

    @TypeConverter
    fun naCas(text: String?): LocalDateTime? = text?.let { LocalDateTime.parse(it) }
}
