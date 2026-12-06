# MeteoDeník

Cvičný projekt z předmětu Mobilní technologie. Aplikace ukazuje aktuální počasí ve vybraných městech
a pamatuje si poslední data, takže je vidět i bez připojení. Města se dají vyhledat, přidat a smazat,
detail města ukazuje teplotu a týdenní historii.

![Seznam měst](docs/lekce-12-offline.png)

## Co aplikace umí

- seznam měst s aktuální teplotou a detail města (dvě obrazovky, Navigation Compose)
- data z Open-Meteo (předpověď i vyhledávání měst)
- offline-first: seznam se čte z Room, síť ho jen doplňuje
- přepínání °C / °F uložené v DataStore
- pravidelná aktualizace počasí přes WorkManager
- export deníku do CSV a sdílení přes FileProvider
- MestaProvider pro čtení měst z jiných aplikací
- čeština a angličtina, vlastní ikona a splashscreen

## Technologie

Kotlin 2.4, Jetpack Compose (Material 3), ViewModel + StateFlow, Navigation Compose, Hilt,
Retrofit 3 + kotlinx.serialization, OkHttp, Room, DataStore, WorkManager, coroutines.
Release build s R8, bezpečnostní audit je v [AUDIT.md](AUDIT.md).

## Jak projekt sestavit

1. Otevřít složku v Android Studiu (Quail 4 nebo novější), JDK 17.
2. Počkat na Gradle Sync a spustit konfiguraci `app` na emulátoru (API 26 a výš).
3. Open-Meteo žádný klíč nepotřebuje. Řádek `meteoApiKlic=...` v `local.properties` je jen ukázka
   z lekce 13 a může chybět.

Testy: `./gradlew test`

Podepsaný release (lekce 14) potřebuje vlastní `keystore.properties` a klíč mimo repozitář,
bez nich jde sestavit jen debug verze.
