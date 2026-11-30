package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.ui.textTeploty

@Composable
fun HistorieSekce(
    nazevMesta: String,
    jednotka: JednotkaTeploty,
    modifier: Modifier = Modifier,
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val chyba = stav.chyba

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(stringResource(R.string.historie_titulek, nazevMesta), style = MaterialTheme.typography.titleSmall)
            OutlinedButton(onClick = { viewModel.nactiHistorii(nazevMesta) }, enabled = !stav.nacitaSe) {
                Text(stringResource(R.string.historie_nacist))
            }
            when {
                stav.nacitaSe -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                chyba != null -> Text(stringResource(chyba), color = MaterialTheme.colorScheme.error)
                stav.hodnoty.isNotEmpty() -> Text(stav.hodnoty.map { textTeploty(it, jednotka) }.joinToString(", "))
            }
        }
    }
}
