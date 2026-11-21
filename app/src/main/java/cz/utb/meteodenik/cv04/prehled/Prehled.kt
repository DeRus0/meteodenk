package cz.utb.meteodenik.cv04.prehled

class MestoJ(nazev: String, teplota: Double) {
    private var nazev: String = ""
    private var teplota: Double = 0.0

    init {
        this.nazev = nazev
        this.teplota = teplota
    }

    fun getNazev(): String {
        return nazev
    }

    fun setNazev(nazev: String) {
        this.nazev = nazev
    }

    fun getTeplota(): Double {
        return teplota
    }

    fun setTeplota(teplota: Double) {
        this.teplota = teplota
    }
}

class Prehled(mesta: ArrayList<MestoJ>?) {
    private var mesta: ArrayList<MestoJ>? = null
    var nacita: Boolean = false
    var chyba: Boolean = false
    var prazdno: Boolean = false

    init {
        this.mesta = mesta
    }

    fun nejteplejsi(): MestoJ? {
        if (mesta == null) {
            return null
        }
        var nej: MestoJ? = null
        for (i in 0 until mesta!!.size) {
            val m = mesta!!.get(i)
            if (nej == null || m.getTeplota() > nej.getTeplota()) {
                nej = m
            }
        }
        return nej
    }

    fun vypis() {
        if (nacita) {
            println("Načítám...")
            return
        }
        if (chyba) {
            println("Chyba")
            return
        }
        if (mesta == null || mesta!!.size == 0) {
            prazdno = true
        }
        if (prazdno) {
            println("Žádná města")
            return
        }
        for (i in 0 until mesta!!.size) {
            val m = mesta!!.get(i)
            println(m.getNazev() + ": " + m.getTeplota() + " C")
        }
        println("Měst: " + mesta!!.size)
        val nej = nejteplejsi()
        if (nej != null) {
            println("Nejtepleji: " + nej.getNazev() + " (" + nej.getTeplota() + " C)")
        }
    }
}

fun main() {
    val seznam = ArrayList<MestoJ>()
    seznam.add(MestoJ("Zlín", 21.4))
    seznam.add(MestoJ("Brno", 23.0))
    seznam.add(MestoJ("Otrokovice", 20.9))
    val prehled = Prehled(seznam)
    prehled.vypis()
}
