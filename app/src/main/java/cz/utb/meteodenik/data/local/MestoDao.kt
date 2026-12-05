package cz.utb.meteodenik.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MestoDao {

    @Transaction
    @Query("SELECT * FROM mesta ORDER BY id")
    fun sledujMestaSMerenimi(): Flow<List<MestoSMerenimi>>

    @Transaction
    @Query("SELECT * FROM mesta WHERE id = :id")
    fun sledujMesto(id: Int): Flow<MestoSMerenimi?>

    @Query("SELECT * FROM mesta ORDER BY id")
    suspend fun vsechnaMesta(): List<MestoEntity>

    @Query("SELECT MAX(zmereno_v) FROM zaznamy WHERE mesto_id = :mestoId")
    suspend fun posledniMereni(mestoId: Int): String?

    // blokujici, jen mimo hlavni vlakno
    @Query(
        "SELECT z.teplota_c FROM zaznamy z JOIN mesta m ON m.id = z.mesto_id " +
            "WHERE m.nazev = :nazevMesta ORDER BY z.zmereno_v DESC LIMIT 7"
    )
    fun posledniTeplotyBlokujici(nazevMesta: String): List<Double>

    // -1 = mesto uz existuje
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozMesto(mesto: MestoEntity): Long

    @Query("DELETE FROM mesta WHERE id = :id")
    suspend fun smazMesto(id: Int)

    @Upsert
    suspend fun ulozZaznam(zaznam: ZaznamEntity)

    // pro MestaProvider - ContentProvider je synchronni, suspend tam nejde
    @Query(
        "SELECT m.id, m.nazev, m.zem_sirka, m.zem_delka, " +
            "(SELECT z.teplota_c FROM zaznamy z WHERE z.mesto_id = m.id ORDER BY z.zmereno_v DESC LIMIT 1) AS teplota_c " +
            "FROM mesta m ORDER BY m.id"
    )
    fun mestaProProvider(): List<MestoProProvider>

    @Query(
        "SELECT m.id, m.nazev, m.zem_sirka, m.zem_delka, " +
            "(SELECT z.teplota_c FROM zaznamy z WHERE z.mesto_id = m.id ORDER BY z.zmereno_v DESC LIMIT 1) AS teplota_c " +
            "FROM mesta m WHERE m.id = :id"
    )
    fun mestoProProvider(id: Int): MestoProProvider?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun vlozMestoBlokujici(mesto: MestoEntity): Long

    @Query("DELETE FROM mesta WHERE id = :id")
    fun smazMestoBlokujici(id: Int): Int
}

data class MestoProProvider(
    val id: Int,
    val nazev: String,
    @ColumnInfo(name = "zem_sirka") val zemSirka: Double,
    @ColumnInfo(name = "zem_delka") val zemDelka: Double,
    @ColumnInfo(name = "teplota_c") val teplotaC: Double?
)
