package cz.utb.meteodenik.data.remote

import cz.utb.meteodenik.data.remote.dto.GeoMistoDto
import cz.utb.meteodenik.data.remote.dto.PredpovedDto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.NalezeneMesto
import cz.utb.meteodenik.model.StavPocasi

fun PredpovedDto.toDomain(): MeteoZaznam = MeteoZaznam(
    teplotaC = naDesetiny(aktualne.teplota),
    vlhkost = aktualne.vlhkost,
    vitrKmh = aktualne.vitr,
    stav = StavPocasi.zKodu(aktualne.kodPocasi),
    cas = aktualne.time
)

fun GeoMistoDto.toDomain(): NalezeneMesto = NalezeneMesto(
    nazev = name,
    sirka = latitude,
    delka = longitude,
    kraj = admin1
)

// Přičtení 0.0 změní -0.0 na 0.0, jinak by se zobrazilo "-0,0 °C".
private fun naDesetiny(hodnota: Double): Double = Math.round(hodnota * 10) / 10.0 + 0.0
