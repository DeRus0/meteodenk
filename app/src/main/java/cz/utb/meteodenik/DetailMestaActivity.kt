package cz.utb.meteodenik

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import cz.utb.meteodenik.ui.DetailObrazovka
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

class DetailMestaActivity : ComponentActivity() {

    companion object {
        const val EXTRA_MESTO = "cz.utb.meteodenik.EXTRA_MESTO"
        const val EXTRA_TEPLOTA = "cz.utb.meteodenik.EXTRA_TEPLOTA"
        private const val TAG = "Cyklus"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "Detail onCreate")
        val nazev = intent.getStringExtra(EXTRA_MESTO) ?: getString(R.string.mesto_nezname)
        val teplota = intent.getDoubleExtra(EXTRA_TEPLOTA, Double.NaN)

        enableEdgeToEdge()
        setContent {
            MeteoDenikTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DetailObrazovka(nazev, teplota, Modifier.padding(innerPadding))
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "Detail onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "Detail onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Detail onDestroy(isFinishing=$isFinishing)")
    }
}
