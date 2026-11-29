package cz.utb.meteodenik.ui.mesta

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository,
    private val nastaveni: Nastaveni
) : ViewModel() {

    private data class StavAkce(
        val nacitaSe: Boolean = false,
        val chyba: DuvodSelhani? = null,
        @StringRes val chybaPridani: Int? = null
    )

    private val stavAkce = MutableStateFlow(StavAkce())

    val uiState: StateFlow<MestaUiState> = combine(
        repository.sledujMesta(),
        nastaveni.jednotka,
        nastaveni.posledniMestoId,
        stavAkce
    ) { mesta, jednotka, posledniId, akce ->
        MestaUiState(
            mesta = mesta,
            posledniMestoId = posledniId,
            jednotka = jednotka,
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
            val chyba = repository.obnovPocasi(vynutit)
            stavAkce.update { it.copy(nacitaSe = false, chyba = chyba) }
        }
    }

    fun prepniJednotku() {
        viewModelScope.launch {
            val nova = when (nastaveni.jednotka.first()) {
                JednotkaTeploty.CELSIUS -> JednotkaTeploty.FAHRENHEIT
                JednotkaTeploty.FAHRENHEIT -> JednotkaTeploty.CELSIUS
            }
            nastaveni.nastavJednotku(nova)
        }
    }

    fun vyberMesto(id: Int) {
        viewModelScope.launch { nastaveni.zapamatujMesto(id) }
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
                        !repository.pridejMesto(nalezene) ->
                            stavAkce.update { it.copy(chybaPridani = R.string.mesto_duplikat) }
                        else -> {
                            poPridani()
                            obnov()
                        }
                    }
                }
            }
        }
    }

    fun smazMesto(id: Int) {
        viewModelScope.launch { repository.smazMesto(id) }
    }

    fun zrusChybuPridani() {
        stavAkce.update { it.copy(chybaPridani = null) }
    }

    private fun jeVSeznamu(nazev: String): Boolean =
        uiState.value.mesta.any { it.mesto.nazev.equals(nazev, ignoreCase = true) }
}
