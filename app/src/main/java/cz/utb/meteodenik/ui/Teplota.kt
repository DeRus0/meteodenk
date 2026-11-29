package cz.utb.meteodenik.ui

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty

@Composable
fun textTeploty(teplotaC: Double, jednotka: JednotkaTeploty): String = when (jednotka) {
    JednotkaTeploty.CELSIUS ->
        stringResource(R.string.teplota_s_jednotkou, teplotaC, stringResource(R.string.jednotka_celsius))
    JednotkaTeploty.FAHRENHEIT ->
        stringResource(R.string.teplota_s_jednotkou, teplotaC * 9 / 5 + 32, stringResource(R.string.jednotka_fahrenheit))
}

@Composable
fun Teplota(
    teplotaC: Double,
    jednotka: JednotkaTeploty,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current
) {
    Text(text = textTeploty(teplotaC, jednotka), modifier = modifier, style = style)
}
