# Lekce 10: sdílení dat

## 10.1 Export do CSV a sdílení přes FileProvider

- `data/CsvExport.kt` zapíše `filesDir/export/meteodenik.csv` na `Dispatchers.IO`
  (UTF-8 s BOM, oddělovač `;`, hodnoty se středníkem nebo uvozovkou se escapují).
- FileProvider má authority `${applicationId}.fileprovider` a `res/xml/file_paths.xml` povoluje jen složku `export/`.
- Tlačítko se sdílením v horní liště otevře share sheet přes `Intent.createChooser`
  s `ACTION_SEND`, typem `text/csv` a `FLAG_GRANT_READ_URI_PERMISSION`.

Obsah souboru po exportu (`adb shell run-as cz.utb.meteodenik cat files/export/meteodenik.csv`):

```
id;mesto;teplota
1;Zlín;0,0
2;Brno;-0,1
3;Ostrava;-0,5
```

Teplota je s desetinnou čárkou, protože český Excel při oddělovači `;` čeká právě čárku.

![](lekce-10-sdileni.png)

## 10.2 Vlastní ContentProvider

- `MestaKontrakt` drží authority `cz.utb.meteodenik.provider`, názvy sloupců, `URI_MESTA` a oba MIME typy.
- `MestaProvider` rozlišuje přes `UriMatcher` seznam (`/mesta`, kód 1) a jedno město (`/mesta/#`, kód 2),
  dotaz respektuje projekci (`MatrixCursor`), po `insert` a `delete` volá `notifyChange()`.
- DAO si provider bere přes Hilt `@EntryPoint` až při prvním dotazu. Provider vzniká ještě před
  `Application.onCreate()`, takže v `onCreate()` by Hilt nemusel být připravený.
- Metody DAO pro provider jsou blokující, protože API ContentProvideru je synchronní.
- Čtení zpět jde přes `MestaProviderKlient` (`use` na kurzoru, `Dispatchers.IO`) a `ProviderTestViewModel`.

Výsledek na obrazovce „Test MestaProvider“:

```
1: Zlín (0,0 °C)
2: Brno (-0,1 °C)
3: Ostrava (-0,5 °C)
Neznámé URI: content://cz.utb.meteodenik.provider/pocasi (kód -1)
getType: vnd.android.cursor.dir/vnd.cz.utb.meteodenik.mesto
getType /3: vnd.android.cursor.item/vnd.cz.utb.meteodenik.mesto
```

Přístup zvenku je odmítnutý, protože provider má `exported="false"`:

```
adb shell content query --uri content://cz.utb.meteodenik.provider/mesta
java.lang.SecurityException: Permission Denial: opening provider cz.utb.meteodenik.data.MestaProvider
from (null) (pid=20244, uid=2000) that is not exported from UID 10235
```

![](lekce-10-provider.png)
