package cz.utb.meteodenik.model

data class Mesto(val id: Int, val nazev: String, val sirka: Double, val delka: Double)

data class NalezeneMesto(val nazev: String, val sirka: Double, val delka: Double, val kraj: String)
