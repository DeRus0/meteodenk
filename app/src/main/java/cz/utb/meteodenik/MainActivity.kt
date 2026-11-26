package cz.utb.meteodenik

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.ui.mesta.SeznamMestObrazovka
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MeteoDenikTheme {
                SeznamMestObrazovka(onMestoKliknuto = { id ->
                    val mesto = MestaZdroj.podleId(id) ?: return@SeznamMestObrazovka
                    val intent = Intent(this, DetailMestaActivity::class.java)
                    intent.putExtra(DetailMestaActivity.EXTRA_MESTO, mesto.nazev)
                    intent.putExtra(DetailMestaActivity.EXTRA_TEPLOTA, mesto.teplotaC ?: Double.NaN)
                    startActivity(intent)
                })
            }
        }
    }
}
