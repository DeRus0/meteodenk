package cz.utb.meteodenik.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R

@Composable
fun DetailObrazovka(nazev: String, teplota: Double, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(nazev, style = MaterialTheme.typography.headlineMedium)
        if (teplota.isNaN()) {
            Text(stringResource(R.string.teplota_chybi))
        } else {
            Text(
                text = stringResource(R.string.teplota_format, teplota),
                style = MaterialTheme.typography.displaySmall
            )
            Text(stringResource(R.string.detail_souhrn, nazev, teplota))
        }
    }
}
