package cz.utb.meteodenik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.navigace.MeteoDenikNavHost
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var repository: MeteoRepository

    private var dataPripravena = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // Musí být před super.onCreate(), jinak se splashscreen neukáže správně.
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Splash zůstane, dokud z databáze nepřijde první seznam měst, aby po něm nebliklo prázdné UI.
        splash.setKeepOnScreenCondition { !dataPripravena }
        lifecycleScope.launch {
            repository.sledujMesta().first()
            dataPripravena = true
        }

        enableEdgeToEdge()
        setContent {
            MeteoDenikTheme {
                MeteoDenikNavHost()
            }
        }
    }
}
