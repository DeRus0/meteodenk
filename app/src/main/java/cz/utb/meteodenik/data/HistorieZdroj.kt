package cz.utb.meteodenik.data

import android.util.Log
import cz.utb.meteodenik.data.local.MestoDao
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named

class HistorieZdroj @Inject constructor(
    private val dao: MestoDao,
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {

    suspend fun tydenniHistorie(nazevMesta: String): List<Double> {
        Log.d("Vlakna", "tydenniHistorie před withContext: ${Thread.currentThread().name}")
        return withContext(ioDispatcher) {
            Log.d("Vlakna", "tydenniHistorie uvnitř withContext: ${Thread.currentThread().name}")
            // Simuluje pomalý zdroj, na hlavním vlákně by zamrzlo celé UI.
            Thread.sleep(2000)
            dao.posledniTeplotyBlokujici(nazevMesta).reversed()
        }
    }
}
