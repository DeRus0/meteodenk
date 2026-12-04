# Bezpečnostní audit MeteoDeníku (lekce 13, cvičení 13.1)

Stav k 26. 11. 2026, debug i release build, emulátor s Androidem 17.

| # | Bod | Nález | Závažnost | Oprava | Stav |
|---|---|---|---|---|---|
| 1 | Tajemství v kódu a v historii Gitu | `git grep` ani `git log -p --all` nenašly heslo ani klíč. `git log -- local.properties` nic nevypíše, soubor nikdy nebyl v repozitáři. | žádná | není potřeba | v pořádku |
| 2 | Exportované aktivity | V release manifestu je `exported="true"` jen `MainActivity` (spouštěcí aktivita musí být exportovaná). | žádná | není potřeba | v pořádku |
| 3 | ContentProvider | `MestaProvider` má `exported="false"`, `adb shell content query` končí `SecurityException`. Selection z URI se do SQL neskládá, dotazy jdou přes Room s parametry. | žádná | není potřeba | v pořádku |
| 4 | FileProvider | `file_paths.xml` zpřístupňuje jen `files/export/`, ne celé `filesDir`. Oprávnění ke čtení se předává jen přes `FLAG_GRANT_READ_URI_PERMISSION`. | žádná | není potřeba | v pořádku |
| 5 | Šifrování komunikace | Obě API jsou na HTTPS. `network_security_config.xml` zakazuje cleartext a věří jen systémovým CA. Pokus o `http://` skončil `UnknownServiceException: CLEARTEXT communication ... not permitted`. | žádná | hotovo v rámci lekce | v pořádku |
| 6 | Logování | Release build loguje přes `Log.w` celé výjimky ze sítě včetně URL, a v ní jsou souřadnice měst uživatele. HTTP log (`HttpLoggingInterceptor`) je zapnutý jen v debug buildu. | nízká | `-assumenosideeffects` pro `android.util.Log` v `keepRules/rules.keep`, texty logů v release DEX už nejsou | opraveno |
| 7 | Data v úložišti | `meteo.db` a DataStore leží v soukromém úložišti aplikace, nešifrované. Obsahují jen názvy měst a počasí. | nízká | šifrování nedává smysl, data nejsou citlivá | přijaté riziko |
| 8 | WebView | Aplikace WebView nepoužívá. | žádná | není potřeba | v pořádku |
| 9 | Oprávnění | `POST_NOTIFICATIONS` je v manifestu, ale aplikace žádnou notifikaci neposílá. `ACCESS_COARSE_LOCATION` se používá a žádá se za běhu. | nízká | `POST_NOTIFICATIONS` odstraněno z manifestu | opraveno |
| 10 | Validace vstupu | Název města se ořízne a prázdný se odmítne. Do API jde jako parametr dotazu přes Retrofit, takže se správně kóduje. Délka není omezená. | nízká | v produkci omezit délku vstupu | přijaté riziko |
| 11 | Task hijacking | Žádná aktivita nemá `taskAffinity` ani `allowTaskReparenting`. Při minSdk 26 zbývá zbytkové riziko, plnou ochranu dává až Android 11. | nízká | není potřeba | přijaté riziko |
| 12 | Release build | R8 je zapnuté (`optimization { enable = true }`), třídy jsou přejmenované, `mapping.txt` vzniká. Release je zatím bez podpisu, ten přidá lekce 14. | žádná | podpis v lekci 14 | v pořádku |
| 13 | Závislosti | Verze jsou na jednom místě v `gradle/libs.versions.toml`. Lint hlásí novější verze, kurz je ale drží záměrně kvůli kompatibilitě. | nízká | aktualizovat po ověření | přijaté riziko |
| Z1 | Zálohy | `allowBackup="true"` a pravidla zálohy jsou jen vzor ze šablony, takže se zálohuje celá databáze i DataStore. Při přenosu na nové zařízení se přenesou i data, která aplikace umí znovu stáhnout. | střední | `allowBackup="false"`, `data_extraction_rules.xml` vylučuje všechny domény pro cloud i přenos mezi zařízeními | opraveno |
| Z2 | Sdílené soubory | Po sdílení zůstává `files/export/meteodenik.csv` v soukromém úložišti. Zvenku je dostupný jen přes dočasně udělené URI. | nízká | v produkci soubor po sdílení mazat | přijaté riziko |

## Co bych doplnil v produkci

1. Omezit délku názvu města a počet měst, aby se nedalo zahltit API ani databázi.
2. Mazat exportovaný CSV soubor, jakmile ho cílová aplikace přečte, nebo ho při dalším startu uklidit.
3. Do CI přidat `./gradlew lint` a kontrolu, že `git ls-files` neobsahuje `local.properties`, `*.jks` ani `keystore.properties`.
