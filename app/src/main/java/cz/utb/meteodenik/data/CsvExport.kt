package cz.utb.meteodenik.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import cz.utb.meteodenik.model.MestoSPocasim
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

object CsvExport {
    private const val NAZEV_SOUBORU = "meteodenik.csv"
    private const val SLOZKA = "export"
    private const val ODDELOVAC = ';'

    suspend fun vytvorCsv(context: Context, mesta: List<MestoSPocasim>): Uri = withContext(Dispatchers.IO) {
        val slozka = File(context.filesDir, SLOZKA).apply { mkdirs() }
        val soubor = File(slozka, NAZEV_SOUBORU)

        // BOM na začátku, aby Excel poznal UTF-8 a správně ukázal diakritiku.
        soubor.bufferedWriter(Charsets.UTF_8).use { zapis ->
            zapis.write("\uFEFF")
            zapis.write("id${ODDELOVAC}mesto${ODDELOVAC}teplota\n")
            for (polozka in mesta) {
                val teplota = polozka.pocasi?.teplotaC?.let { String.format(Locale.forLanguageTag("cs"), "%.1f", it) } ?: ""
                zapis.write("${polozka.mesto.id}$ODDELOVAC${escapuj(polozka.mesto.nazev)}$ODDELOVAC$teplota\n")
            }
        }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", soubor)
    }

    fun sdilejIntent(uri: Uri): Intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    private fun escapuj(hodnota: String): String =
        if (hodnota.contains(ODDELOVAC) || hodnota.contains('"') || hodnota.contains('\n')) {
            "\"" + hodnota.replace("\"", "\"\"") + "\""
        } else {
            hodnota
        }
}
