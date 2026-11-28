package cz.utb.meteodenik.ui.mesta

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.MeteoZaznam
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {

    private val repository: MeteoRepository = Repozitare.meteo

    private data class StavAkce(
        val nacitaSe: Boolean = false,
        val chyba: DuvodSelhani? = null,
        @StringRes val chybaPridani: Int? = null
    )

    private val pocasi = MutableStateFlow<Map<Int, MeteoZaznam>>(emptyMap())
    private val stavAkce = MutableStateFlow(StavAkce())

    val uiState: StateFlow<MestaUiState> = combine(
        MestaZdroj.mesta,
        savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null),
        pocasi,
        stavAkce
    ) { mesta, vybraneId, pocasiMest, akce ->
        MestaUiState(
            mesta = mesta.map { MestoSPocasim(it, pocasiMest[it.id]) },
            vybraneMestoId = vybraneId,
            nacitaSe = akce.nacitaSe,
            chyba = akce.chyba,
            chybaPridani = akce.chybaPridani
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MestaUiState(nacitaSe = true)
    )

    init {
        obnov()
    }

    fun obnov(vynutit: Boolean = false) {
        viewModelScope.launch {
            stavAkce.update { it.copy(nacitaSe = true, chyba = null) }
            val vysledky = MestaZdroj.mesta.value.map { mesto ->
                async { mesto.id to repository.aktualniPocasi(mesto, vynutit) }
            }.awaitAll()

            var chyba: DuvodSelhani? = null
            for ((id, vysledek) in vysledky) {
                when (vysledek) {
                    is VysledekSite.Uspech -> pocasi.update { it + (id to vysledek.data) }
                    is VysledekSite.Selhani -> if (chyba == null) chyba = vysledek.duvod
                }
            }
            stavAkce.update { it.copy(nacitaSe = false, chyba = chyba) }
        }
    }

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
    }

    fun pridejMesto(nazev: String, poPridani: () -> Unit) {
        val hledany = nazev.trim()
        if (hledany.isBlank()) return
        if (jeVSeznamu(hledany)) {
            stavAkce.update { it.copy(chybaPridani = R.string.mesto_duplikat) }
            return
        }
        viewModelScope.launch {
            when (val vysledek = repository.najdiMesta(hledany)) {
                is VysledekSite.Selhani -> stavAkce.update { it.copy(chyba = vysledek.duvod) }
                is VysledekSite.Uspech -> {
                    val nalezene = vysledek.data.firstOrNull()
                    when {
                        nalezene == null ->
                            stavAkce.update { it.copy(chybaPridani = R.string.mesto_nenalezeno) }
                        jeVSeznamu(nalezene.nazev) ->
                            stavAkce.update { it.copy(chybaPridani = R.string.mesto_duplikat) }
                        else -> {
                            MestaZdroj.pridej(nalezene)
                            poPridani()
                            obnov()
                        }
                    }
                }
            }
        }
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
    }

    fun zrusChybuPridani() {
        stavAkce.update { it.copy(chybaPridani = null) }
    }

    private fun jeVSeznamu(nazev: String): Boolean =
        MestaZdroj.mesta.value.any { it.nazev.equals(nazev, ignoreCase = true) }
}
