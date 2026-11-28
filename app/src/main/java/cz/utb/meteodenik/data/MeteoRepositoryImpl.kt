package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.remote.GeoApi
import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.Sit
import cz.utb.meteodenik.data.remote.toDomain
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.NalezeneMesto

class MeteoRepositoryImpl(
    private val meteoApi: MeteoApi,
    private val geoApi: GeoApi
) : MeteoRepository {

    private data class ZaznamVCache(val zaznam: MeteoZaznam, val ulozenoMs: Long)

    private val cache = mutableMapOf<Int, ZaznamVCache>()

    override suspend fun aktualniPocasi(mesto: Mesto, vynutit: Boolean): VysledekSite<MeteoZaznam> {
        val ulozeny = cache[mesto.id]
        if (!vynutit && ulozeny != null && System.currentTimeMillis() - ulozeny.ulozenoMs < PLATNOST_CACHE_MS) {
            return VysledekSite.Uspech(ulozeny.zaznam)
        }
        val vysledek = bezpecneVolani { meteoApi.aktualniPocasi(mesto.sirka, mesto.delka).toDomain() }
        if (vysledek is VysledekSite.Uspech) {
            cache[mesto.id] = ZaznamVCache(vysledek.data, System.currentTimeMillis())
        }
        return vysledek
    }

    override suspend fun najdiMesta(nazev: String): VysledekSite<List<NalezeneMesto>> =
        bezpecneVolani { geoApi.najdiMesta(nazev).results.map { it.toDomain() } }

    private companion object {
        const val PLATNOST_CACHE_MS = 10 * 60 * 1000L
    }
}

object Repozitare {
    val meteo: MeteoRepository by lazy { MeteoRepositoryImpl(Sit.meteoApi, Sit.geoApi) }
}
