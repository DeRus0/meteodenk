package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow

interface MeteoRepository {
    fun sledujMesta(): Flow<List<MestoSPocasim>>
    fun sledujMesto(id: Int): Flow<MestoSPocasim?>

    suspend fun obnovPocasi(vynutit: Boolean = false): DuvodSelhani?
    suspend fun pridejMesto(mesto: NalezeneMesto): Boolean
    suspend fun smazMesto(id: Int)
    suspend fun najdiMesta(nazev: String): VysledekSite<List<NalezeneMesto>>
}
