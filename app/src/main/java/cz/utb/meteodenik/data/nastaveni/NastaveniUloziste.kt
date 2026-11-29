package cz.utb.meteodenik.data.nastaveni

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

enum class JednotkaTeploty { CELSIUS, FAHRENHEIT }

interface Nastaveni {
    val jednotka: Flow<JednotkaTeploty>
    val posledniMestoId: Flow<Int?>
    suspend fun nastavJednotku(jednotka: JednotkaTeploty)
    suspend fun zapamatujMesto(id: Int)
}

// Delegát smí být v projektu jen jednou, jinak vzniknou dvě instance nad stejným souborem.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nastaveni")

@Singleton
class NastaveniUloziste @Inject constructor(
    @ApplicationContext private val context: Context
) : Nastaveni {

    private val data: Flow<Preferences> = context.dataStore.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    override val jednotka: Flow<JednotkaTeploty> = data
        .map { prefs ->
            prefs[KLIC_JEDNOTKA]
                ?.let { ulozena -> JednotkaTeploty.entries.find { it.name == ulozena } }
                ?: JednotkaTeploty.CELSIUS
        }
        .distinctUntilChanged()

    override val posledniMestoId: Flow<Int?> = data
        .map { prefs -> prefs[KLIC_POSLEDNI_MESTO] }
        .distinctUntilChanged()

    override suspend fun nastavJednotku(jednotka: JednotkaTeploty) {
        context.dataStore.edit { it[KLIC_JEDNOTKA] = jednotka.name }
    }

    override suspend fun zapamatujMesto(id: Int) {
        context.dataStore.edit { it[KLIC_POSLEDNI_MESTO] = id }
    }

    private companion object {
        val KLIC_JEDNOTKA = stringPreferencesKey("jednotka_teploty")
        val KLIC_POSLEDNI_MESTO = intPreferencesKey("posledni_mesto_id")
    }
}
