package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object MestaZdroj {
    private val _mesta = MutableStateFlow(
        listOf(
            Mesto(1, "Zlín", 18.5),
            Mesto(2, "Brno", 21.0),
            Mesto(3, "Uherské Hradiště", null)
        )
    )
    val mesta: StateFlow<List<Mesto>> = _mesta.asStateFlow()

    fun pridej(nazev: String) {
        _mesta.update { seznam ->
            val noveId = (seznam.maxOfOrNull { it.id } ?: 0) + 1
            seznam + Mesto(noveId, nazev, null)
        }
    }

    fun smaz(id: Int) {
        _mesta.update { seznam -> seznam.filterNot { it.id == id } }
    }

    fun podleId(id: Int): Mesto? = _mesta.value.find { it.id == id }
}
