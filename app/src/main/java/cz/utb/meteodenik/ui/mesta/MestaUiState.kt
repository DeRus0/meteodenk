package cz.utb.meteodenik.ui.mesta

import androidx.annotation.StringRes
import cz.utb.meteodenik.model.Mesto

data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val vybraneMestoId: Int? = null,
    val nacitaSe: Boolean = false,
    @StringRes val chyba: Int? = null
)
