package cz.utb.meteodenik

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.ui.mesta.MestaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MestaViewModelTest {

    private val repository = FakeMeteoRepository()
    private val nastaveni = FakeNastaveni()

    @Before
    fun nastavDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun vratDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `pri chybe site se do stavu dostane duvod selhani`() = runTest {
        repository.chybaObnovy = DuvodSelhani.BEZ_PRIPOJENI
        val viewModel = MestaViewModel(repository, nastaveni)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val stav = viewModel.uiState.value
        assertEquals(DuvodSelhani.BEZ_PRIPOJENI, stav.chyba)
        assertFalse(stav.nacitaSe)
        assertEquals(1, stav.mesta.size)
    }

    @Test
    fun `bez chyby je stav hotovy a bez chyby`() = runTest {
        val viewModel = MestaViewModel(repository, nastaveni)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val stav = viewModel.uiState.value
        assertNull(stav.chyba)
        assertFalse(stav.nacitaSe)
        assertEquals(1, repository.pocetObnov)
    }

    @Test
    fun `prepnuti jednotky se ulozi do nastaveni`() = runTest {
        val viewModel = MestaViewModel(repository, nastaveni)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        advanceUntilIdle()

        viewModel.prepniJednotku()
        advanceUntilIdle()

        assertEquals(JednotkaTeploty.FAHRENHEIT, nastaveni.jednotka.first())
        assertEquals(JednotkaTeploty.FAHRENHEIT, viewModel.uiState.value.jednotka)
    }
}
