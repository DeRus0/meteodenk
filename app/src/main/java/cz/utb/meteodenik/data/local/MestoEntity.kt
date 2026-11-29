package cz.utb.meteodenik.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.time.LocalDateTime

@Entity(tableName = "mesta", indices = [Index(value = ["nazev"], unique = true)])
data class MestoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nazev: String,
    @ColumnInfo(name = "zem_sirka") val zemSirka: Double,
    @ColumnInfo(name = "zem_delka") val zemDelka: Double
)

@Entity(
    tableName = "zaznamy",
    foreignKeys = [
        ForeignKey(
            entity = MestoEntity::class,
            parentColumns = ["id"],
            childColumns = ["mesto_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("mesto_id")]
)
data class ZaznamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "mesto_id") val mestoId: Int,
    @ColumnInfo(name = "teplota_c") val teplotaC: Double,
    val vlhkost: Int,
    @ColumnInfo(name = "vitr_kmh") val vitrKmh: Double,
    @ColumnInfo(name = "kod_pocasi") val kodPocasi: Int,
    @ColumnInfo(name = "cas_mereni") val casMereni: String,
    @ColumnInfo(name = "zmereno_v") val zmerenoV: LocalDateTime
)

data class MestoSMerenimi(
    @Embedded val mesto: MestoEntity,
    @Relation(parentColumn = "id", entityColumn = "mesto_id")
    val zaznamy: List<ZaznamEntity>
)
