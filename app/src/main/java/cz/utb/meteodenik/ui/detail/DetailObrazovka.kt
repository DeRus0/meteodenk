package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.mesta.ChybovyRadek
import cz.utb.meteodenik.ui.popis
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun DetailObrazovka(onZpet: () -> Unit, viewModel: DetailViewModel = viewModel()) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    DetailObsah(stav = stav, onZpet = onZpet, onZkusitZnovu = viewModel::nacti)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailObsah(
    stav: DetailUiState,
    onZpet: () -> Unit,
    onZkusitZnovu: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val mesto = stav.mesto

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(mesto?.nazev ?: stringResource(R.string.mesto_nezname)) },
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
            val pocasi = stav.pocasi
            if (stav.nacitaSe) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            stav.chyba?.let { duvod ->
                ChybovyRadek(duvod = duvod, onZkusitZnovu = onZkusitZnovu)
            }
            when {
                mesto == null -> Text(stringResource(R.string.mesto_nezname))
                pocasi == null -> if (!stav.nacitaSe) Text(stringResource(R.string.teplota_chybi))
                else -> {
                    Text(
                        text = stringResource(R.string.teplota_format, pocasi.teplotaC),
                        style = MaterialTheme.typography.displaySmall
                    )
                    Text(stringResource(pocasi.stav.popis()), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.detail_souhrn, mesto.nazev, pocasi.teplotaC))
                    Text(stringResource(R.string.detail_vlhkost, pocasi.vlhkost))
                    Text(stringResource(R.string.detail_vitr, pocasi.vitrKmh))
                    Text(stringResource(R.string.detail_cas, pocasi.cas.replace('T', ' ')))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailObsahPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(
                mesto = Mesto(2, "Brno", 49.1951, 16.6068),
                pocasi = MeteoZaznam(21.0, 55, 8.5, StavPocasi.JASNO, "2026-11-26T12:00")
            ),
            onZpet = {}
        )
    }
}

@Preview(name = "Neznámé město", showBackground = true)
@Composable
private fun DetailObsahNeznamePreview() {
    MeteoDenikTheme {
        DetailObsah(stav = DetailUiState(null), onZpet = {})
    }
}
