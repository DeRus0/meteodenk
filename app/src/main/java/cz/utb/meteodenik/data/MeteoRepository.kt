package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow

interface MeteoRepository {
    fun sledujMesta(): Flow<List<MestoSPocasim>>
    fun sledujMesto(id: Int): Flow<MestoSPocasim?>

    /** Stáhne nové počasí do databáze. Vrací null, když se to povedlo. */
    suspend fun obnovPocasi(vynutit: Boolean = false): DuvodSelhani?

    /** Vrací false, když město se stejným názvem už v databázi je. */
    suspend fun pridejMesto(mesto: NalezeneMesto): Boolean
    suspend fun smazMesto(id: Int)
    suspend fun najdiMesta(nazev: String): VysledekSite<List<NalezeneMesto>>
}
