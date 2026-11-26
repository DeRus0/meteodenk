package cz.utb.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun VizitkaKarta(jmeno: String, obor: String, email: String, modifier: Modifier = Modifier) {
    val inicialy = jmeno.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1) }
    val popisAvataru = stringResource(R.string.vizitka_avatar_popis, jmeno)
    val popisEmailu = stringResource(R.string.vizitka_email_popis, email)

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .semantics { contentDescription = popisAvataru },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = inicialy,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(jmeno, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = obor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = email,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { contentDescription = popisEmailu }
                )
            }
        }
    }
}

@Preview(name = "Vizitka - světlá", showBackground = true)
@Preview(name = "Vizitka - tmavá", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Vizitka - velké písmo", showBackground = true, fontScale = 1.5f)
@Composable
private fun VizitkaKartaPreview() {
    MeteoDenikTheme {
        VizitkaKarta(
            jmeno = stringResource(R.string.vizitka_ukazka_jmeno),
            obor = stringResource(R.string.vizitka_ukazka_obor),
            email = stringResource(R.string.vizitka_ukazka_email)
        )
    }
}
