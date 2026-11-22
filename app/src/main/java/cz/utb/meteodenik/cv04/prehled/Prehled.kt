package cz.utb.meteodenik.cv04.prehled

data class Mesto(val nazev: String, val teplota: Double)

fun Double.jakoCelsia(): String = "$this C"

sealed interface StavPrehledu {
    data object Nacita : StavPrehledu
    data object Chyba : StavPrehledu
    data object Prazdno : StavPrehledu
    data class Hotovo(val mesta: List<Mesto>) : StavPrehledu
}

class Prehled(private val mesta: List<Mesto>) {
    val stav: StavPrehledu
        get() = if (mesta.isEmpty()) StavPrehledu.Prazdno else StavPrehledu.Hotovo(mesta)

    fun nejteplejsi(): Mesto? = mesta.maxByOrNull { it.teplota }

    fun vypis() {
        when (val s = stav) {
            StavPrehledu.Nacita -> println("Načítám...")
            StavPrehledu.Chyba -> println("Chyba")
            StavPrehledu.Prazdno -> println("Žádná města")
            is StavPrehledu.Hotovo -> {
                s.mesta.forEach { println("${it.nazev}: ${it.teplota.jakoCelsia()}") }
                println("Měst: ${s.mesta.size}")
                nejteplejsi()?.let { println("Nejtepleji: ${it.nazev} (${it.teplota.jakoCelsia()})") }
            }
        }
    }
}

fun main() {
    Prehled(listOf(Mesto("Zlín", 21.4), Mesto("Brno", 23.0), Mesto("Otrokovice", 20.9))).vypis()
}
