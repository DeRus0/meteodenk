package cz.utb.meteodenik.ui.mesta

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistorieUiState(
    val nacitaSe: Boolean = false,
    val hodnoty: List<Double> = emptyList(),
    @StringRes val chyba: Int? = null
)

@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorieUiState())
    val uiState: StateFlow<HistorieUiState> = _uiState.asStateFlow()

    fun nactiHistorii(nazevMesta: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                val hodnoty = zdroj.tydenniHistorie(nazevMesta)
                _uiState.update { it.copy(nacitaSe = false, hodnoty = hodnoty) }
            } catch (e: CancellationException) {
                _uiState.update { it.copy(nacitaSe = false) }
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(nacitaSe = false, chyba = R.string.historie_chyba) }
            }
        }
    }
}
