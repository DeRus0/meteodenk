package cz.utb.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

internal val ukazkovaMesta = listOf(
    Mesto(1, "Zlín", 18.5),
    Mesto(2, "Brno", 21.0),
    Mesto(3, "Uherské Hradiště", null)
)

@Composable
fun MestoKarta(mesto: Mesto, onSmazat: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val popisAvataru = stringResource(R.string.mesto_avatar_popis, mesto.nazev)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .semantics { contentDescription = popisAvataru },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mesto.nazev.take(1),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(mesto.nazev, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (mesto.teplotaC != null) {
                        stringResource(R.string.teplota_format, mesto.teplotaC)
                    } else {
                        stringResource(R.string.teplota_chybi)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val popisSmazani = stringResource(R.string.mesto_smazat_popis, mesto.nazev)
            TextButton(
                onClick = onSmazat,
                modifier = Modifier.semantics { contentDescription = popisSmazani }
            ) {
                Text(stringResource(R.string.mesto_smazat))
            }
        }
    }
}

@Composable
fun PridatMestoRadek(
    nazev: String,
    onNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    jeChyba: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = nazev,
            onValueChange = onNazevChange,
            label = { Text(stringResource(R.string.mesto_pole_label)) },
            singleLine = true,
            isError = jeChyba,
            supportingText = if (jeChyba) {
                { Text(stringResource(R.string.mesto_duplikat)) }
            } else {
                null
            },
            modifier = Modifier.weight(1f)
        )
        Button(onClick = onPridat, enabled = nazev.isNotBlank()) {
            Text(stringResource(R.string.mesto_pridat))
        }
    }
}

@Composable
fun MestaSeznam(mesta: List<Mesto>, onSmazatMesto: (Int) -> Unit, modifier: Modifier = Modifier) {
    if (mesta.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.mesta_prazdno))
        }
    } else {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = mesta, key = { mesto -> mesto.id }) { mesto ->
                MestoKarta(mesto, onSmazat = { onSmazatMesto(mesto.id) })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MestaObsah(
    mesta: List<Mesto>,
    novyNazev: String,
    onNovyNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    onSmazatMesto: (Int) -> Unit,
    jeDuplikat: Boolean,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.mesta_titulek)) }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PolohaKarta()
            PridatMestoRadek(
                nazev = novyNazev,
                onNazevChange = onNovyNazevChange,
                onPridat = onPridat,
                jeChyba = jeDuplikat
            )
            HorizontalDivider()
            Text(
                text = pluralStringResource(R.plurals.mesta_pocet, mesta.size, mesta.size),
                style = MaterialTheme.typography.labelLarge
            )
            MestaSeznam(mesta, onSmazatMesto)
        }
    }
}

@Composable
fun MestaObrazovka(modifier: Modifier = Modifier) {
    var novyNazev by rememberSaveable { mutableStateOf("") }
    var mesta by remember { mutableStateOf(ukazkovaMesta) }
    var jeDuplikat by remember { mutableStateOf(false) }

    MestaObsah(
        mesta = mesta,
        novyNazev = novyNazev,
        onNovyNazevChange = {
            novyNazev = it
            jeDuplikat = false
        },
        onPridat = {
            val nazev = novyNazev.trim()
            if (mesta.any { it.nazev.equals(nazev, ignoreCase = true) }) {
                jeDuplikat = true
            } else {
                val noveId = (mesta.maxOfOrNull { it.id } ?: 0) + 1
                mesta = mesta + Mesto(noveId, nazev, null)
                novyNazev = ""
            }
        },
        onSmazatMesto = { id -> mesta = mesta.filterNot { it.id == id } },
        jeDuplikat = jeDuplikat,
        modifier = modifier
    )
}

@Preview(name = "Karta - světlá", showBackground = true)
@Preview(name = "Karta - tmavá", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MestoKartaPreview() {
    MeteoDenikTheme {
        MestoKarta(ukazkovaMesta.first(), onSmazat = {})
    }
}

@Preview(name = "Obrazovka - světlá", showBackground = true)
@Preview(name = "Obrazovka - tmavá", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MestaObsahPreview() {
    MeteoDenikTheme {
        MestaObsah(ukazkovaMesta, "", {}, {}, {}, jeDuplikat = false)
    }
}

@Preview(name = "Obrazovka - prázdný seznam", showBackground = true)
@Composable
private fun MestaObsahPrazdnyPreview() {
    MeteoDenikTheme {
        MestaObsah(emptyList(), "", {}, {}, {}, jeDuplikat = false)
    }
}

@Preview(name = "Obrazovka - duplikát", showBackground = true)
@Composable
private fun MestaObsahDuplikatPreview() {
    MeteoDenikTheme {
        MestaObsah(ukazkovaMesta, "Brno", {}, {}, {}, jeDuplikat = true)
    }
}
