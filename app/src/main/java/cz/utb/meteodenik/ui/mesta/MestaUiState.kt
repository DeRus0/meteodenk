package cz.utb.meteodenik.ui.mesta

import androidx.annotation.StringRes
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam

data class MestoSPocasim(val mesto: Mesto, val pocasi: MeteoZaznam?)

data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),
    val vybraneMestoId: Int? = null,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null,
    @StringRes val chybaPridani: Int? = null
)
