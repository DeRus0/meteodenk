package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object MestaZdroj {
    private val _mesta = MutableStateFlow(
        listOf(
            Mesto(1, "Zlín", 49.2265, 17.6683),
            Mesto(2, "Brno", 49.1951, 16.6068),
            Mesto(3, "Ostrava", 49.8209, 18.2625)
        )
    )
    val mesta: StateFlow<List<Mesto>> = _mesta.asStateFlow()

    fun pridej(nalezene: NalezeneMesto) {
        _mesta.update { seznam ->
            val noveId = (seznam.maxOfOrNull { it.id } ?: 0) + 1
            seznam + Mesto(noveId, nalezene.nazev, nalezene.sirka, nalezene.delka)
        }
    }

    fun smaz(id: Int) {
        _mesta.update { seznam -> seznam.filterNot { it.id == id } }
    }

    fun podleId(id: Int): Mesto? = _mesta.value.find { it.id == id }
}
