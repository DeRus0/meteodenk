package cz.utb.meteodenik

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeMeteoRepository : MeteoRepository {

    var chybaObnovy: DuvodSelhani? = null
    var pocetObnov = 0
        private set

    private val mesta = MutableStateFlow(
        listOf(MestoSPocasim(Mesto(1, "Zlín", 49.2265, 17.6683), null))
    )

    override fun sledujMesta(): Flow<List<MestoSPocasim>> = mesta

    override fun sledujMesto(id: Int): Flow<MestoSPocasim?> =
        mesta.map { seznam -> seznam.find { it.mesto.id == id } }

    override suspend fun obnovPocasi(vynutit: Boolean): DuvodSelhani? {
        pocetObnov++
        return chybaObnovy
    }

    override suspend fun pridejMesto(mesto: NalezeneMesto): Boolean {
        if (mesta.value.any { it.mesto.nazev == mesto.nazev }) return false
        mesta.update { it + MestoSPocasim(Mesto(it.size + 1, mesto.nazev, mesto.sirka, mesto.delka), null) }
        return true
    }

    override suspend fun smazMesto(id: Int) {
        mesta.update { seznam -> seznam.filterNot { it.mesto.id == id } }
    }

    override suspend fun najdiMesta(nazev: String): VysledekSite<List<NalezeneMesto>> =
        VysledekSite.Uspech(listOf(NalezeneMesto(nazev, 0.0, 0.0, "")))
}

class FakeNastaveni : Nastaveni {
    override val jednotka = MutableStateFlow(JednotkaTeploty.CELSIUS)
    override val posledniMestoId = MutableStateFlow<Int?>(null)

    override suspend fun nastavJednotku(jednotka: JednotkaTeploty) {
        this.jednotka.value = jednotka
    }

    override suspend fun zapamatujMesto(id: Int) {
        posledniMestoId.value = id
    }
}
