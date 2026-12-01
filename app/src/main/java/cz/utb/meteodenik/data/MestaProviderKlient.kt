package cz.utb.meteodenik.data

import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named

data class MestoZProvideru(val id: Long, val nazev: String, val teplota: Double?)

class MestaProviderKlient @Inject constructor(
    @ApplicationContext private val context: Context,
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {

    suspend fun vsechnaMesta(): List<MestoZProvideru> = nacti(MestaKontrakt.URI_MESTA)

    suspend fun mesto(id: Long): List<MestoZProvideru> =
        nacti(ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, id))

    suspend fun nacti(uri: Uri): List<MestoZProvideru> = withContext(ioDispatcher) {
        val projekce = arrayOf(MestaKontrakt.SLOUPEC_ID, MestaKontrakt.SLOUPEC_NAZEV, MestaKontrakt.SLOUPEC_TEPLOTA)
        val kurzor = context.contentResolver.query(uri, projekce, null, null, null)
            ?: return@withContext emptyList()
        kurzor.use { it.naMesta() }
    }

    private fun Cursor.naMesta(): List<MestoZProvideru> {
        val sloupecId = getColumnIndexOrThrow(MestaKontrakt.SLOUPEC_ID)
        val sloupecNazev = getColumnIndexOrThrow(MestaKontrakt.SLOUPEC_NAZEV)
        val sloupecTeplota = getColumnIndexOrThrow(MestaKontrakt.SLOUPEC_TEPLOTA)
        val vysledek = mutableListOf<MestoZProvideru>()
        while (moveToNext()) {
            vysledek += MestoZProvideru(
                id = getLong(sloupecId),
                nazev = getString(sloupecNazev),
                teplota = if (isNull(sloupecTeplota)) null else getDouble(sloupecTeplota)
            )
        }
        return vysledek
    }
}
