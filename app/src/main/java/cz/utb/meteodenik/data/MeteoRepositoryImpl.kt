package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import cz.utb.meteodenik.data.local.doDomeny
import cz.utb.meteodenik.data.remote.GeoApi
import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.naEntitu
import cz.utb.meteodenik.data.remote.toDomain
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import dagger.Lazy
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Named

// API jsou Lazy, protože vytvoření OkHttp klienta trvá přes sekundu (StrictMode hlásil newSSLContext
// na hlavním vlákně). Klient se tak vytvoří až při prvním volání, a to už na ioDispatcher.
class MeteoRepositoryImpl @Inject constructor(
    private val dao: MestoDao,
    private val meteoApi: Lazy<MeteoApi>,
    private val geoApi: Lazy<GeoApi>,
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) : MeteoRepository {

    override fun sledujMesta(): Flow<List<MestoSPocasim>> =
        dao.sledujMestaSMerenimi().map { seznam -> seznam.map { it.doDomeny() } }

    override fun sledujMesto(id: Int): Flow<MestoSPocasim?> =
        dao.sledujMesto(id).map { it?.doDomeny() }

    override suspend fun obnovPocasi(vynutit: Boolean): DuvodSelhani? = withContext(ioDispatcher) {
        dao.vsechnaMesta()
            .map { mesto -> async { obnovMesto(mesto, vynutit) } }
            .awaitAll()
            .firstOrNull { it != null }
    }

    private suspend fun obnovMesto(mesto: MestoEntity, vynutit: Boolean): DuvodSelhani? {
        val ted = LocalDateTime.now()
        val posledni = dao.posledniMereni(mesto.id)?.let { LocalDateTime.parse(it) }
        if (!vynutit && posledni != null && Duration.between(posledni, ted) < PLATNOST_DAT) {
            return null
        }
        return when (val vysledek = bezpecneVolani { meteoApi.get().aktualniPocasi(mesto.zemSirka, mesto.zemDelka) }) {
            is VysledekSite.Uspech -> {
                dao.ulozZaznam(vysledek.data.naEntitu(mesto.id, ted))
                null
            }
            is VysledekSite.Selhani -> vysledek.duvod
        }
    }

    override suspend fun pridejMesto(mesto: NalezeneMesto): Boolean =
        dao.vlozMesto(MestoEntity(nazev = mesto.nazev, zemSirka = mesto.sirka, zemDelka = mesto.delka)) != -1L

    override suspend fun smazMesto(id: Int) = dao.smazMesto(id)

    override suspend fun najdiMesta(nazev: String): VysledekSite<List<NalezeneMesto>> =
        withContext(ioDispatcher) {
            bezpecneVolani { geoApi.get().najdiMesta(nazev).results.map { it.toDomain() } }
        }

    private companion object {
        val PLATNOST_DAT: Duration = Duration.ofMinutes(10)
    }
}
