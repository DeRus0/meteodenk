package cz.utb.meteodenik.data.local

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

    // Blokující dotaz, smí se volat jen mimo hlavní vlákno.
    @Query(
        "SELECT z.teplota_c FROM zaznamy z JOIN mesta m ON m.id = z.mesto_id " +
            "WHERE m.nazev = :nazevMesta ORDER BY z.zmereno_v DESC LIMIT 7"
    )
    fun posledniTeplotyBlokujici(nazevMesta: String): List<Double>

    // Vrací -1, když město se stejným názvem už existuje.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozMesto(mesto: MestoEntity): Long

    @Query("DELETE FROM mesta WHERE id = :id")
    suspend fun smazMesto(id: Int)

    @Upsert
    suspend fun ulozZaznam(zaznam: ZaznamEntity)
}
