package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

suspend fun <T> bezpecneVolani(volani: suspend () -> T): VysledekSite<T> {
    return try {
        VysledekSite.Uspech(volani())
    } catch (e: CancellationException) {
        // Zrušení korutiny nesmíme spolknout, jinak by se nezastavila.
        throw e
    } catch (e: HttpException) {
        Log.w("Sit", "HTTP ${e.code()}", e)
        val duvod = when (e.code()) {
            429 -> DuvodSelhani.PRILIS_MNOHO_DOTAZU
            in 400..499 -> DuvodSelhani.CHYBA_POZADAVKU
            else -> DuvodSelhani.CHYBA_SERVERU
        }
        VysledekSite.Selhani(duvod)
    } catch (e: SerializationException) {
        Log.w("Sit", "Neplatná odpověď", e)
        VysledekSite.Selhani(DuvodSelhani.NEPLATNA_ODPOVED)
    } catch (e: SocketTimeoutException) {
        Log.w("Sit", "Timeout", e)
        VysledekSite.Selhani(DuvodSelhani.SERVER_NEODPOVIDA)
    } catch (e: UnknownHostException) {
        Log.w("Sit", "Bez připojení", e)
        VysledekSite.Selhani(DuvodSelhani.BEZ_PRIPOJENI)
    } catch (e: IOException) {
        Log.w("Sit", "Jiná chyba sítě", e)
        VysledekSite.Selhani(DuvodSelhani.JINA_CHYBA_SITE)
    }
}
