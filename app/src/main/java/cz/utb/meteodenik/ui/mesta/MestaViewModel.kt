package cz.utb.meteodenik.ui.mesta

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.MestaZdroj
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {

    private val _chyba = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<MestaUiState> = combine(
        MestaZdroj.mesta,
        savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null),
        _chyba
    ) { mesta, vybraneId, chyba ->
        MestaUiState(mesta = mesta, vybraneMestoId = vybraneId, chyba = chyba)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MestaUiState(mesta = MestaZdroj.mesta.value)
    )

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
    }

    fun pridejMesto(nazev: String): Boolean {
        val upraveny = nazev.trim()
        if (upraveny.isBlank()) return false
        if (MestaZdroj.mesta.value.any { it.nazev.equals(upraveny, ignoreCase = true) }) {
            _chyba.value = R.string.mesto_duplikat
            return false
        }
        MestaZdroj.pridej(upraveny)
        return true
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
    }

    fun zrusChybu() {
        _chyba.value = null
    }
}
