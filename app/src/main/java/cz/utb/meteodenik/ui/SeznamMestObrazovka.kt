package cz.utb.meteodenik.ui

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.DetailMestaActivity
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.UKAZKOVA_MESTA

@Composable
fun SeznamMestObrazovka(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Column(modifier = modifier) {
        Text(
            text = stringResource(
                R.string.seznam_titulek_pocet,
                pluralStringResource(R.plurals.pocet_zaznamu, UKAZKOVA_MESTA.size, UKAZKOVA_MESTA.size)
            ),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )
        PolohaKarta(Modifier.padding(horizontal = 16.dp))
        UKAZKOVA_MESTA.forEach { mesto ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = stringResource(R.string.otevri_detail)) {
                        val intent = Intent(context, DetailMestaActivity::class.java)
                        intent.putExtra(DetailMestaActivity.EXTRA_MESTO, mesto.nazev)
                        intent.putExtra(DetailMestaActivity.EXTRA_TEPLOTA, mesto.teplota)
                        context.startActivity(intent)
                    }
                    .padding(16.dp)
            ) {
                Text(mesto.nazev, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.teplota_format, mesto.teplota))
            }
        }
    }
}
