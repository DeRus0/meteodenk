package cz.utb.meteodenik.ui.mesta

import android.content.Intent
import android.widget.Toast
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.CsvExport
import cz.utb.meteodenik.model.MestoSPocasim
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

@Composable
fun TlacitkoExportCsv(mesta: List<MestoSPocasim>, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val nadpisVyberu = stringResource(R.string.export_chooser)
    val textChyby = stringResource(R.string.export_selhal)

    IconButton(
        modifier = modifier,
        enabled = mesta.isNotEmpty(),
        onClick = {
            scope.launch {
                try {
                    val uri = CsvExport.vytvorCsv(context, mesta)
                    context.startActivity(Intent.createChooser(CsvExport.sdilejIntent(uri), nadpisVyberu))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: IOException) {
                    Toast.makeText(context, textChyby, Toast.LENGTH_LONG).show()
                }
            }
        }
    ) {
        Icon(painterResource(R.drawable.ic_sdilet), contentDescription = stringResource(R.string.export_csv_popis))
    }
}
