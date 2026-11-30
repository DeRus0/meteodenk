# Lekce 09: práce na pozadí

## Postup z lekce (StrictMode, Hilt Worker, WorkManager)

- `MeteoAplikace` zapíná v debug buildu StrictMode s `penaltyLog()` a `penaltyDeathOnNetwork()`.
- Tlačítko „Aktualizovat hned“ spustí jednorázový `AktualizaceWorker`, v Logcatu (tag `meteo`) se objevilo
  `Počasí obnoveno (pokus 1)`.
- Tlačítko „Naplánovat aktualizaci“ zařadí periodickou práci `denni-aktualizace` (15 minut, síť, baterie není slabá,
  exponenciální backoff 30 s).

StrictMode hned při prvním spuštění našel skutečný problém:

```
StrictMode policy violation; ~duration=1121 ms: android.os.strictmode.CustomViolation: newSSLContext
```

Hilt vytvářel `OkHttpClient` (a s ním SSL kontext) na hlavním vlákně, protože ho potřeboval už při vytvoření
repository pro `MestaViewModel`. Oprava: repository dostává `MeteoApi` a `GeoApi` jako `dagger.Lazy` a volá je
až uvnitř `withContext(ioDispatcher)`. Po opravě StrictMode nic nehlásí.

### Vynucené spuštění periodické práce

Na Androidu 17 (API 37) příkaz z lekce úlohu nenajde, protože WorkManager registruje úlohy ve vlastním namespace:

```
adb shell cmd jobscheduler run -f cz.utb.meteodenik 2
Could not find job 2 in package cz.utb.meteodenik / user 0

adb shell cmd jobscheduler run -f -n androidx.work.systemjobscheduler cz.utb.meteodenik 2
Running job [FORCED]
```

Ani tak se ale worker nespustil. WorkManager 2.11 si sám hlídá periodu a vypsal
`Delaying execution for cz.utb.meteodenik.prace.AktualizaceWorker because it is being executed before schedule.`

## 9.1 Dispatcher přes Hilt

- `di/DispatcherModul.kt` poskytuje `@Named("io") Dispatchers.IO`.
- `HistorieZdroj` dostává dispatcher v konstruktoru, `tydenniHistorie()` je `suspend` a pomalou práci
  (`Thread.sleep(2000)` a blokující dotaz do Roomu) dělá uvnitř `withContext(ioDispatcher)`.
- `HistorieViewModel` drží `HistorieUiState(nacitaSe, hodnoty, chyba)` a má dva `catch` bloky:
  `CancellationException` se posílá dál, ostatní výjimky se ukážou jako chyba.

Důkaz z Logcatu (tag `Vlakna`):

```
tydenniHistorie před withContext: main
tydenniHistorie uvnitř withContext: DefaultDispatcher-worker-3
```

Během dvou sekund načítání šel seznam normálně posouvat, UI nezamrzlo.

## 9.2 HistorieWorker

- `prace/HistorieWorker` je `@HiltWorker`, dostává `HistorieZdroj`, název města čte z `inputData`
  a počet hodnot vrací v `Data`. Při výjimce vrací `Result.retry()`, dokud `runAttemptCount < 3`,
  potom `Result.failure()`.
- `Planovac.naplanujHistorii()` zařadí unikátní periodickou práci `historie-aktualizace`
  (15 minut, `UPDATE`, síť, baterie není slabá, tag `meteo`, exponenciální backoff 30 s).
- UI čte stav přímo z WorkManageru přes `getWorkInfosForUniqueWorkFlow(...).collectAsStateWithLifecycle(...)`,
  ViewModel na to žádný `Context` nepotřebuje.

Po klepnutí na „Naplánovat“ worker hned proběhl (`Historie pro Zlín, počet hodnot: 3`) a stav v aplikaci
zůstal `ENQUEUED`. Periodická práce se po každém běhu vrací do `ENQUEUED`, stav `SUCCEEDED` nikdy nemá.

Omezení podle `adb shell dumpsys jobscheduler`:

```
Required constraints: BATTERY_NOT_LOW CONNECTIVITY FLEXIBILITY
```

![](lekce-09-historie-worker.png)
