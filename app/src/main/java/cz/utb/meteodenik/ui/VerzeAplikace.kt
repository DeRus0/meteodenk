package cz.utb.meteodenik.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cz.utb.meteodenik.BuildConfig
import cz.utb.meteodenik.R

@Composable
fun VerzeAplikace(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(
            R.string.verze_aplikace,
            stringResource(R.string.app_name),
            BuildConfig.VERSION_NAME,
            BuildConfig.VERSION_CODE
        ),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}
