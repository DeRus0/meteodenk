package cz.utb.meteodenik.data.local

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi

fun MestoEntity.doDomeny(): Mesto = Mesto(id, nazev, zemSirka, zemDelka)

fun ZaznamEntity.doDomeny(): MeteoZaznam = MeteoZaznam(
    teplotaC = teplotaC,
    vlhkost = vlhkost,
    vitrKmh = vitrKmh,
    stav = StavPocasi.zKodu(kodPocasi),
    cas = casMereni
)

fun MestoSMerenimi.doDomeny(): MestoSPocasim = MestoSPocasim(
    mesto = mesto.doDomeny(),
    pocasi = zaznamy.maxByOrNull { it.zmerenoV }?.doDomeny()
)
