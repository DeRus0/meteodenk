package cz.utb.meteodenik.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import cz.utb.meteodenik.R

private const val OPRAVNENI_POLOHA = Manifest.permission.ACCESS_COARSE_LOCATION

enum class StavOpravneni { NEZNAMY, ODMITNUTO, ODMITNUTO_NATRVALO, UDELENO }

@Composable
fun PolohaKarta(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var uzPozadano by rememberSaveable { mutableStateOf(false) }
    var stav by remember { mutableStateOf(StavOpravneni.NEZNAMY) }
    var poloha by remember { mutableStateOf<Location?>(null) }

    fun zjistiStav() {
        stav = when {
            maOpravneni(context) -> StavOpravneni.UDELENO
            activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, OPRAVNENI_POLOHA) ->
                StavOpravneni.ODMITNUTO
            uzPozadano -> StavOpravneni.ODMITNUTO_NATRVALO
            else -> StavOpravneni.NEZNAMY
        }
        if (stav == StavOpravneni.UDELENO) {
            poloha = prectiPolohu(context)
        }
    }

    val launcher = rememberLauncherForActivityResult(RequestPermission()) {
        uzPozadano = true
        zjistiStav()
    }

    // Po návratu z nastavení se oprávnění mohlo změnit, proto stav zjišťujeme při každém ON_RESUME.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, udalost ->
            if (udalost == Lifecycle.Event.ON_RESUME) zjistiStav()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (stav) {
                StavOpravneni.NEZNAMY -> {
                    Button(onClick = { launcher.launch(OPRAVNENI_POLOHA) }) {
                        Text(stringResource(R.string.poloha_zjistit))
                    }
                }
                StavOpravneni.ODMITNUTO -> {
                    Text(stringResource(R.string.poloha_vysvetleni))
                    Button(onClick = { launcher.launch(OPRAVNENI_POLOHA) }) {
                        Text(stringResource(R.string.poloha_pokracovat))
                    }
                }
                StavOpravneni.ODMITNUTO_NATRVALO -> {
                    Text(stringResource(R.string.poloha_bez_opravneni))
                    Button(onClick = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        context.startActivity(intent)
                    }) {
                        Text(stringResource(R.string.otevrit_nastaveni))
                    }
                }
                StavOpravneni.UDELENO -> {
                    Text(stringResource(R.string.poloha_povolena))
                    val p = poloha
                    if (p == null) {
                        Text(stringResource(R.string.poloha_neznama))
                    } else {
                        Text(stringResource(R.string.poloha_souradnice, p.latitude, p.longitude))
                    }
                }
            }
        }
    }
}

private fun maOpravneni(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, OPRAVNENI_POLOHA) == PackageManager.PERMISSION_GRANTED

private fun prectiPolohu(context: Context): Location? {
    if (!maOpravneni(context)) return null
    val manager = context.getSystemService(LocationManager::class.java)
    return try {
        manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: manager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
    } catch (e: SecurityException) {
        null
    }
}
