# Lekce 06: žádost o polohu

Oprávnění: `ACCESS_COARSE_LOCATION`. Kód je v `ui/PolohaKarta.kt`.

Před každým pokusem jsem stav vynuloval:

```
adb shell pm revoke cz.utb.meteodenik android.permission.ACCESS_COARSE_LOCATION
adb shell pm clear-permission-flags cz.utb.meteodenik android.permission.ACCESS_COARSE_LOCATION user-set user-fixed
```

| Stav | Co uživatel vidí | Snímek |
|---|---|---|
| NEZNAMY | Tlačítko „Zjistit polohu“, po klepnutí systémový dialog | ![](lekce-06-poloha-1-neznamy.png) |
| ODMITNUTO | Po prvním odmítnutí naše vysvětlení a tlačítko „Pokračovat“, teprve potom znovu dialog | ![](lekce-06-poloha-2-odmitnuto.png) |
| ODMITNUTO_NATRVALO | Po druhém odmítnutí už se dialog neukáže, je tu text a tlačítko „Otevřít nastavení“ | ![](lekce-06-poloha-3-natrvalo.png) |
| UDELENO | „Poloha je povolena“ a souřadnice, nebo text, že poloha zatím není známá | ![](lekce-06-poloha-4-udeleno.png) |

Stav se zjišťuje znovu při každém `ON_RESUME`, takže po návratu z nastavení karta hned ukáže správný stav.

## Proč COARSE a ne FINE

MeteoDeník potřebuje jen vědět, ve kterém městě uživatel je. Na to stačí přesnost na kilometry. Přesná poloha by byla citlivější údaj, uživatel by jí méně věřil a Google Play by se ptal, proč ji aplikace potřebuje.

## Poznámka k emulátoru

`getLastKnownLocation()` vrací jen polohu, kterou si systém už pamatuje, o novou nežádá. Na čerstvém emulátoru vracela `null` i po `adb emu geo fix 17.6683 49.2265`, proto snímek stavu UDELENO ukazuje text „Poloha zatím není známá“. Právě kvůli tomu musí kód `null` ošetřit.
