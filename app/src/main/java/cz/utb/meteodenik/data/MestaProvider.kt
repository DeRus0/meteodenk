package cz.utb.meteodenik.data

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.util.Log
import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import cz.utb.meteodenik.data.local.MestoProProvider
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

class MestaProvider : ContentProvider() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface ProviderEntryPoint {
        fun mestoDao(): MestoDao
    }

    // Provider vzniká dřív než Application.onCreate(), Hilt ještě nemusí být připravený.
    // Proto si DAO vezmeme až při prvním dotazu, ne v onCreate().
    private val dao: MestoDao by lazy {
        val context = requireNotNull(context).applicationContext
        EntryPointAccessors.fromApplication(context, ProviderEntryPoint::class.java).mestoDao()
    }

    private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(MestaKontrakt.AUTHORITY, MestaKontrakt.CESTA_MESTA, KOD_SEZNAM)
        addURI(MestaKontrakt.AUTHORITY, "${MestaKontrakt.CESTA_MESTA}/#", KOD_POLOZKA)
    }

    override fun onCreate(): Boolean {
        Log.d("Provider", "MestaProvider.onCreate")
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val mesta = when (uriMatcher.match(uri)) {
            KOD_SEZNAM -> dao.mestaProProvider()
            KOD_POLOZKA -> listOfNotNull(dao.mestoProProvider(ContentUris.parseId(uri).toInt()))
            else -> throw neznameUri(uri)
        }
        val sloupce = projection ?: MestaKontrakt.VSECHNY_SLOUPCE
        val kurzor = MatrixCursor(sloupce)
        for (mesto in mesta) {
            kurzor.addRow(sloupce.map { hodnotaSloupce(mesto, it) })
        }
        kurzor.setNotificationUri(requireNotNull(context).contentResolver, uri)
        return kurzor
    }

    override fun getType(uri: Uri): String = when (uriMatcher.match(uri)) {
        KOD_SEZNAM -> MestaKontrakt.MIME_SEZNAM
        KOD_POLOZKA -> MestaKontrakt.MIME_POLOZKA
        else -> throw neznameUri(uri)
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri {
        if (uriMatcher.match(uri) != KOD_SEZNAM) throw neznameUri(uri)
        val nazev = values?.getAsString(MestaKontrakt.SLOUPEC_NAZEV)
        val sirka = values?.getAsDouble(MestaKontrakt.SLOUPEC_SIRKA)
        val delka = values?.getAsDouble(MestaKontrakt.SLOUPEC_DELKA)
        require(!nazev.isNullOrBlank() && sirka != null && delka != null) {
            "Chybí nazev, sirka nebo delka"
        }
        val id = dao.vlozMestoBlokujici(MestoEntity(nazev = nazev, zemSirka = sirka, zemDelka = delka))
        require(id != -1L) { "Město $nazev už existuje" }
        notifikuj()
        return ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, id)
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        if (uriMatcher.match(uri) != KOD_POLOZKA) throw neznameUri(uri)
        val pocet = dao.smazMestoBlokujici(ContentUris.parseId(uri).toInt())
        if (pocet > 0) notifikuj()
        return pocet
    }

    // Úprava města přes provider nedává smysl: název i souřadnice pocházejí z geokódování
    // a teplotu zapisuje jen aplikace sama po stažení z Open-Meteo.
    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = throw UnsupportedOperationException("Úprava měst přes provider není podporovaná")

    private fun hodnotaSloupce(mesto: MestoProProvider, sloupec: String): Any? = when (sloupec) {
        MestaKontrakt.SLOUPEC_ID -> mesto.id
        MestaKontrakt.SLOUPEC_NAZEV -> mesto.nazev
        MestaKontrakt.SLOUPEC_SIRKA -> mesto.zemSirka
        MestaKontrakt.SLOUPEC_DELKA -> mesto.zemDelka
        MestaKontrakt.SLOUPEC_TEPLOTA -> mesto.teplotaC
        else -> throw IllegalArgumentException("Neznámý sloupec: $sloupec")
    }

    private fun notifikuj() {
        requireNotNull(context).contentResolver.notifyChange(MestaKontrakt.URI_MESTA, null)
    }

    private fun neznameUri(uri: Uri) =
        IllegalArgumentException("Neznámé URI: $uri (kód ${uriMatcher.match(uri)})")

    private companion object {
        const val KOD_SEZNAM = 1
        const val KOD_POLOZKA = 2
    }
}
