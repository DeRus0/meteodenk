package cz.utb.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.prace.Planovac
import cz.utb.meteodenik.ui.PolohaKarta
import cz.utb.meteodenik.ui.VerzeAplikace
import cz.utb.meteodenik.ui.popis
import cz.utb.meteodenik.ui.textTeploty
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

internal val ukazkovaMesta = listOf(
    MestoSPocasim(Mesto(1, "Zlín", 49.2265, 17.6683), MeteoZaznam(18.5, 70, 12.0, StavPocasi.POLOJASNO, "2026-11-26T12:00")),
    MestoSPocasim(Mesto(2, "Brno", 49.1951, 16.6068), MeteoZaznam(21.0, 55, 8.5, StavPocasi.JASNO, "2026-11-26T12:00")),
    MestoSPocasim(Mesto(3, "Uherské Hradiště", 49.0698, 17.4597), null)
)

@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    onProviderTest: () -> Unit,
    viewModel: MestaViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    SeznamMestObsah(
        stav = stav,
        onMestoKliknuto = { id ->
            viewModel.vyberMesto(id)
            onMestoKliknuto(id)
        },
        onPridejMesto = viewModel::pridejMesto,
        onSmazMesto = viewModel::smazMesto,
        onZrusChybu = viewModel::zrusChybuPridani,
        onObnovit = { viewModel.obnov(vynutit = true) },
        onPrepniJednotku = viewModel::prepniJednotku,
        onProviderTest = onProviderTest
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeznamMestObsah(
    stav: MestaUiState,
    onMestoKliknuto: (Int) -> Unit,
    onPridejMesto: (String, () -> Unit) -> Unit,
    onSmazMesto: (Int) -> Unit,
    onZrusChybu: () -> Unit,
    onObnovit: () -> Unit,
    onPrepniJednotku: () -> Unit,
    onProviderTest: () -> Unit,
    modifier: Modifier = Modifier,
    ukazNastroje: Boolean = true
) {
    var novyNazev by rememberSaveable { mutableStateOf("") }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.mesta_titulek)) },
                actions = {
                    TlacitkoExportCsv(stav.mesta)
                    val popisJednotky = stringResource(R.string.akce_prepnout_jednotku)
                    TextButton(
                        onClick = onPrepniJednotku,
                        modifier = Modifier.semantics { contentDescription = popisJednotky }
                    ) {
                        Text(
                            stringResource(
                                when (stav.jednotka) {
                                    JednotkaTeploty.CELSIUS -> R.string.jednotka_celsius
                                    JednotkaTeploty.FAHRENHEIT -> R.string.jednotka_fahrenheit
                                }
                            )
                        )
                    }
                    TextButton(onClick = onObnovit, enabled = !stav.nacitaSe) {
                        Text(stringResource(R.string.akce_obnovit))
                    }
                }
            )
        }
    ) { innerPadding ->
        MestaSeznam(
            mesta = stav.mesta,
            posledniMestoId = stav.posledniMestoId,
            jednotka = stav.jednotka,
            onMestoKliknuto = onMestoKliknuto,
            onSmazatMesto = onSmazMesto,
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            if (stav.nacitaSe) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }
            stav.chyba?.let { duvod ->
                item { ChybovyRadek(duvod = duvod, onZkusitZnovu = onObnovit) }
            }
            if (ukazNastroje) {
                item { PolohaKarta() }
                item { PraceNaPozadiRadek() }
                item {
                    OutlinedButton(onClick = onProviderTest) {
                        Text(stringResource(R.string.provider_titulek))
                    }
                }
                item { VerzeAplikace() }
                stav.mesta.firstOrNull()?.let { prvni ->
                    item { HistorieSekce(nazevMesta = prvni.mesto.nazev, jednotka = stav.jednotka) }
                }
            }
            item {
                PridatMestoRadek(
                    nazev = novyNazev,
                    onNazevChange = {
                        novyNazev = it
                        onZrusChybu()
                    },
                    onPridat = { onPridejMesto(novyNazev) { novyNazev = "" } },
                    chyba = stav.chybaPridani
                )
            }
            item { HorizontalDivider() }
            item {
                Text(
                    text = pluralStringResource(R.plurals.mesta_pocet, stav.mesta.size, stav.mesta.size),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun PraceNaPozadiRadek(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { Planovac.naplanujDenniAktualizaci(context) }) {
            Text(stringResource(R.string.akce_naplanovat_aktualizaci))
        }
        OutlinedButton(onClick = { Planovac.aktualizujHned(context) }) {
            Text(stringResource(R.string.akce_aktualizovat_hned))
        }
    }
}

@Composable
fun MestoKarta(
    polozka: MestoSPocasim,
    vybrane: Boolean,
    jednotka: JednotkaTeploty,
    onClick: () -> Unit,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mesto = polozka.mesto
    val pocasi = polozka.pocasi
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        border = if (vybrane) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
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
                    text = if (pocasi != null) {
                        stringResource(
                            R.string.mesto_pocasi,
                            textTeploty(pocasi.teplotaC, jednotka),
                            stringResource(pocasi.stav.popis())
                        )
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
    @StringRes chyba: Int?,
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
            isError = chyba != null,
            supportingText = if (chyba != null) {
                { Text(stringResource(chyba)) }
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
fun MestaSeznam(
    mesta: List<MestoSPocasim>,
    posledniMestoId: Int?,
    jednotka: JednotkaTeploty,
    onMestoKliknuto: (Int) -> Unit,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    zahlavi: LazyListScope.() -> Unit = {}
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        zahlavi()
        if (mesta.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.mesta_prazdno),
                    modifier = Modifier.padding(vertical = 32.dp)
                )
            }
        } else {
            items(items = mesta, key = { it.mesto.id }) { polozka ->
                val id = polozka.mesto.id
                MestoKarta(
                    polozka = polozka,
                    vybrane = id == posledniMestoId,
                    jednotka = jednotka,
                    onClick = { onMestoKliknuto(id) },
                    onSmazat = { onSmazatMesto(id) }
                )
            }
        }
    }
}

@Preview(name = "Seznam - světlý", showBackground = true)
@Preview(name = "Seznam - tmavý", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SeznamMestObsahPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta, posledniMestoId = 2),
            onMestoKliknuto = {},
            onPridejMesto = { _, _ -> },
            onSmazMesto = {},
            onZrusChybu = {},
            onObnovit = {},
            onPrepniJednotku = {},
            onProviderTest = {},
            ukazNastroje = false
        )
    }
}

@Preview(name = "Seznam - prázdný", showBackground = true)
@Composable
private fun SeznamMestObsahPrazdnyPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(chyba = DuvodSelhani.BEZ_PRIPOJENI),
            onMestoKliknuto = {},
            onPridejMesto = { _, _ -> },
            onSmazMesto = {},
            onZrusChybu = {},
            onObnovit = {},
            onPrepniJednotku = {},
            onProviderTest = {},
            ukazNastroje = false
        )
    }
}

@Preview(name = "Seznam - duplikát", showBackground = true)
@Composable
private fun SeznamMestObsahChybaPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta, chybaPridani = R.string.mesto_duplikat),
            onMestoKliknuto = {},
            onPridejMesto = { _, _ -> },
            onSmazMesto = {},
            onZrusChybu = {},
            onObnovit = {},
            onPrepniJednotku = {},
            onProviderTest = {},
            ukazNastroje = false
        )
    }
}
