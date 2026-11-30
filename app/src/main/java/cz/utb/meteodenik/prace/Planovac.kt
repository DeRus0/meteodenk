package cz.utb.meteodenik.prace

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object Planovac {
    const val TAG = "meteo"
    const val KLIC_VYNUTIT = "vynutit"
    const val KLIC_OBNOVENO_V = "obnovenoV"
    const val KLIC_DUVOD = "duvod"
    const val KLIC_MESTO = "mesto"
    const val KLIC_POCET_HODNOT = "pocetHodnot"
    const val JMENO_DENNI_AKTUALIZACE = "denni-aktualizace"
    const val JMENO_HISTORIE = "historie-aktualizace"
    private const val JMENO_AKTUALIZACE_HNED = "aktualizace-hned"

    private val omezeni = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .setRequiresBatteryNotLow(true)
        .build()

    fun naplanujDenniAktualizaci(context: Context) {
        // 15 minut je nejkratší interval, který WorkManager pro periodickou práci dovolí.
        val pozadavek = PeriodicWorkRequestBuilder<AktualizaceWorker>(15, TimeUnit.MINUTES)
            .setConstraints(omezeni)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag(TAG)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(JMENO_DENNI_AKTUALIZACE, ExistingPeriodicWorkPolicy.UPDATE, pozadavek)
    }

    fun aktualizujHned(context: Context) {
        val pozadavek = OneTimeWorkRequestBuilder<AktualizaceWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setInputData(workDataOf(KLIC_VYNUTIT to true))
            .addTag(TAG)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(JMENO_AKTUALIZACE_HNED, ExistingWorkPolicy.REPLACE, pozadavek)
    }

    fun naplanujHistorii(context: Context, nazevMesta: String) {
        val pozadavek = PeriodicWorkRequestBuilder<HistorieWorker>(15, TimeUnit.MINUTES)
            .setConstraints(omezeni)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .setInputData(workDataOf(KLIC_MESTO to nazevMesta))
            .addTag(TAG)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(JMENO_HISTORIE, ExistingPeriodicWorkPolicy.UPDATE, pozadavek)
    }
}
