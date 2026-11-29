package cz.utb.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class AktualizaceWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parametry: WorkerParameters,
    private val repository: MeteoRepository
) : CoroutineWorker(context, parametry) {

    override suspend fun doWork(): Result {
        val vynutit = inputData.getBoolean(Planovac.KLIC_VYNUTIT, false)
        val duvod = repository.obnovPocasi(vynutit)

        return when (duvod) {
            null -> {
                Log.d(Planovac.TAG, "Počasí obnoveno (pokus ${runAttemptCount + 1})")
                Result.success(workDataOf(Planovac.KLIC_OBNOVENO_V to System.currentTimeMillis()))
            }
            // Bez sítě nebo při výpadku serveru má smysl to zkusit znovu, chybný požadavek se sám nespraví.
            DuvodSelhani.BEZ_PRIPOJENI,
            DuvodSelhani.SERVER_NEODPOVIDA,
            DuvodSelhani.PRILIS_MNOHO_DOTAZU,
            DuvodSelhani.CHYBA_SERVERU,
            DuvodSelhani.JINA_CHYBA_SITE -> {
                Log.d(Planovac.TAG, "Obnova selhala: $duvod, zkusím znovu")
                Result.retry()
            }
            DuvodSelhani.CHYBA_POZADAVKU,
            DuvodSelhani.NEPLATNA_ODPOVED ->
                Result.failure(workDataOf(Planovac.KLIC_DUVOD to duvod.name))
        }
    }
}
