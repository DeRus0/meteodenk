package cz.utb.meteodenik.data

import android.net.Uri
import androidx.core.net.toUri
import cz.utb.meteodenik.BuildConfig

object MestaKontrakt {
    // debug ma .debug na konci, napevno by to padalo na INSTALL_FAILED_CONFLICTING_PROVIDER
    val AUTHORITY = "${BuildConfig.APPLICATION_ID}.provider"
    const val CESTA_MESTA = "mesta"

    val URI_MESTA: Uri = "content://$AUTHORITY/$CESTA_MESTA".toUri()

    const val SLOUPEC_ID = "_id"
    const val SLOUPEC_NAZEV = "nazev"
    const val SLOUPEC_SIRKA = "sirka"
    const val SLOUPEC_DELKA = "delka"
    const val SLOUPEC_TEPLOTA = "teplota"

    val VSECHNY_SLOUPCE = arrayOf(SLOUPEC_ID, SLOUPEC_NAZEV, SLOUPEC_SIRKA, SLOUPEC_DELKA, SLOUPEC_TEPLOTA)

    const val MIME_SEZNAM = "vnd.android.cursor.dir/vnd.cz.utb.meteodenik.mesto"
    const val MIME_POLOZKA = "vnd.android.cursor.item/vnd.cz.utb.meteodenik.mesto"
}
