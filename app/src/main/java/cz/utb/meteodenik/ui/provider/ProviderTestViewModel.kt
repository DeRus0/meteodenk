package cz.utb.meteodenik.ui.provider

import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaKontrakt
import cz.utb.meteodenik.data.MestaProviderKlient
import cz.utb.meteodenik.data.MestoZProvideru
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ProviderVysledek {
    data object Nic : ProviderVysledek
    data class Mesta(val mesta: List<MestoZProvideru>) : ProviderVysledek
    data class Chyba(val zprava: String) : ProviderVysledek
}

@HiltViewModel
class ProviderTestViewModel @Inject constructor(
    private val klient: MestaProviderKlient
) : ViewModel() {

    private val _vysledek = MutableStateFlow<ProviderVysledek>(ProviderVysledek.Nic)
    val vysledek: StateFlow<ProviderVysledek> = _vysledek.asStateFlow()

    fun nactiVsechna() = spust { klient.vsechnaMesta() }

    fun nactiMesto(id: Long) = spust { klient.mesto(id) }

    fun zkusNeznamouCestu() = spust {
        klient.nacti("content://${MestaKontrakt.AUTHORITY}/pocasi".toUri())
    }

    private fun spust(dotaz: suspend () -> List<MestoZProvideru>) {
        viewModelScope.launch {
            _vysledek.value = try {
                ProviderVysledek.Mesta(dotaz())
            } catch (e: IllegalArgumentException) {
                ProviderVysledek.Chyba(e.message.orEmpty())
            }
        }
    }
}
