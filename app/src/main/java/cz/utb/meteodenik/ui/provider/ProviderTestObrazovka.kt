package cz.utb.meteodenik.ui.provider

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.MestaKontrakt
import cz.utb.meteodenik.data.MestoZProvideru

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderTestObrazovka(onZpet: () -> Unit, viewModel: ProviderTestViewModel = hiltViewModel()) {
    val vysledek by viewModel.vysledek.collectAsStateWithLifecycle()
    val resolver = LocalContext.current.contentResolver

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.provider_titulek)) },
                navigationIcon = {
                    TextButton(onClick = onZpet) { Text(stringResource(R.string.zpet)) }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = viewModel::nactiVsechna) { Text(stringResource(R.string.provider_vsechna)) }
            Button(onClick = { viewModel.nactiMesto(2) }) { Text(stringResource(R.string.provider_mesto_2)) }
            Button(onClick = viewModel::zkusNeznamouCestu) { Text(stringResource(R.string.provider_neznama)) }

            when (val v = vysledek) {
                ProviderVysledek.Nic -> Unit
                is ProviderVysledek.Chyba -> Text(v.zprava, color = MaterialTheme.colorScheme.error)
                is ProviderVysledek.Mesta -> v.mesta.forEach { Text(radek(it)) }
            }

            Text(
                text = "getType: ${resolver.getType(MestaKontrakt.URI_MESTA)}\n" +
                    "getType /3: ${resolver.getType(MestaKontrakt.URI_MESTA.buildUpon().appendPath("3").build())}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Composable
private fun radek(mesto: MestoZProvideru): String =
    if (mesto.teplota != null) {
        stringResource(R.string.provider_radek, mesto.id, mesto.nazev, mesto.teplota)
    } else {
        stringResource(R.string.provider_radek_bez_mereni, mesto.id, mesto.nazev)
    }
