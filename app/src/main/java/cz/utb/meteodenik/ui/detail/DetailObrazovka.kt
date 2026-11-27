package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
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
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun DetailObrazovka(onZpet: () -> Unit, viewModel: DetailViewModel = viewModel()) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    DetailObsah(stav = stav, onZpet = onZpet)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailObsah(stav: DetailUiState, onZpet: () -> Unit, modifier: Modifier = Modifier) {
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
            when {
                mesto == null -> Text(stringResource(R.string.mesto_nezname))
                mesto.teplotaC == null -> Text(stringResource(R.string.teplota_chybi))
                else -> {
                    Text(
                        text = stringResource(R.string.teplota_format, mesto.teplotaC),
                        style = MaterialTheme.typography.displaySmall
                    )
                    Text(stringResource(R.string.detail_souhrn, mesto.nazev, mesto.teplotaC))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailObsahPreview() {
    MeteoDenikTheme {
        DetailObsah(stav = DetailUiState(Mesto(2, "Brno", 21.0)), onZpet = {})
    }
}

@Preview(name = "Neznámé město", showBackground = true)
@Composable
private fun DetailObsahNeznamePreview() {
    MeteoDenikTheme {
        DetailObsah(stav = DetailUiState(null), onZpet = {})
    }
}
