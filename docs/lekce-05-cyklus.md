# Lekce 05: tabulka životního cyklu

Zařízení: emulátor Medium Phone, Android 17 (API 37), aplikace s targetSdk 36.
Logy jsem četl v Logcatu s filtrem `tag:Cyklus`. Aplikaci jsem spouštěl z ikony.

| Scénář | Předpoklad | Naměřeno |
|---|---|---|
| Start z ikony | onCreate, onStart, onResume | onCreate(savedInstanceState=null), onStart, onResume |
| Otočení displeje | onPause, onStop, onSaveInstanceState, onDestroy, onCreate, onStart, onResume | onPause, onStop, onSaveInstanceState, onDestroy(isFinishing=false), onCreate(savedInstanceState=Bundle), onStart, onResume |
| Tlačítko Home | onPause, onStop | onPause, onStop, onSaveInstanceState |
| Návrat do aplikace | onRestart, onStart, onResume | onRestart, onStart, onResume |
| Back na MainActivity | onPause, onStop (od Androidu 12 se kořenová aktivita nezavírá) | onPause, onStop, onDestroy(isFinishing=true) |
| Home, `adb shell am kill cz.utb.meteodenik`, návrat | onCreate s uloženým Bundle | před killem onPause, onStop, onSaveInstanceState; po návratu onCreate(savedInstanceState=Bundle), onStart, onResume |

Detail (klik na město, potom Back): MainActivity onPause, Detail onCreate, MainActivity onStop a onSaveInstanceState, po Back Detail onPause, MainActivity onRestart, onStart, onResume, Detail onStop a onDestroy(isFinishing=true).

## Otočení podrobněji

Při otočení se aktivita opravdu zničí a vytvoří znovu. `isFinishing` je `false`, protože systém aktivitu ruší jen kvůli změně konfigurace a hned ji vytvoří znovu. Nová instance dostane v `onCreate` neprázdný `savedInstanceState`, takže pozná, že nejde o první start.

## Co mě překvapilo

`onSaveInstanceState` se volá i po stisku Home, ne jen při otočení. Systém neví, jestli se aplikace vrátí, nebo ji zabije, proto si stav uloží vždy.

Back na hlavní obrazovce aktivitu zavřel (`isFinishing=true`), přestože jsem čekal jen onStop. Při dalším spuštění proto přišel `onCreate` s `savedInstanceState=null`.

Po `am kill` proces opravdu neexistoval (`pidof` nic nevypsal), ale po návratu systém aktivitě předal uložený Bundle. Kill tedy není totéž co zavření aplikace uživatelem.
