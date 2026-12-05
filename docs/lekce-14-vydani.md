# Lekce 14: vydání

## 14.1 Podepsaný release bundle a čistá historie

Keystore `meteodenik-upload.jks` je mimo projekt v `~/klice/`, alias `upload`, RSA 2048, platnost 10950 dní:

```
keytool -list -v -keystore ~/klice/meteodenik-upload.jks
Alias name: upload
Owner: CN=Martin, O=MeteoDenik, C=CZ
Valid from: Thu Nov 26 20:49:04 CET 2026 until: Sat Nov 18 20:49:04 CET 2056
```

Hesla jsou v `keystore.properties` v kořeni projektu. Ten soubor je stejně jako `*.jks`, `*.keystore`
a `local.properties` v `.gitignore`. `app/build.gradle.kts` ho čte jen když existuje, takže projekt jde
sestavit i bez něj (release pak jen nebude podepsaný).

Výstupy:

- `app/build/outputs/bundle/release/app-release.aab` (bez `-unsigned` v názvu)
- kopie do `vydani/meteodenik-v1.aab` (mimo Git) a `vydani/mapping-v1.txt` (v Gitu, bez něj nejde přečíst stack trace z release buildu)

Kontrola podpisu:

```
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
Signer #1 certificate DN: CN=Martin, O=MeteoDenik, C=CZ

apksigner verify --print-certs app/build/outputs/apk/debug/app-debug.apk
Signer #1 certificate DN: C=US, O=Android, CN=Android Debug
```

Kontrola Gitu, oba příkazy nevypsaly nic:

```
git ls-files | grep -E '\.jks$|\.keystore$|keystore\.properties|local\.properties'
git log --all --name-only --format= | grep -E '\.jks$|\.keystore$|keystore\.properties|local\.properties'
```

Debug build má `applicationIdSuffix = ".debug"`. Authority `MestaProvider` se proto skládá z `applicationId`
(v manifestu `${applicationId}.provider`, v kódu z `BuildConfig.APPLICATION_ID`), jinak by debug a release
nešly nainstalovat vedle sebe. Na emulátoru jsou teď obě: `cz.utb.meteodenik` i `cz.utb.meteodenik.debug`.

## 14.2 Ikona, splashscreen a verze

- Adaptivní ikona: `mipmap-anydpi/ic_launcher.xml` má pozadí `@color/ic_launcher_background` (#0B4F6C),
  popředí i monochromatickou vrstvu `@drawable/ic_meteo` (slunce a mrak). Celý motiv leží v bezpečné zóně,
  takže ho kruhová maska neořízne. Protože je minSdk 26, adaptivní ikonu použije každé zařízení
  a rastrové ikony ze šablony jsem smazal.
- Splashscreen: knihovna `androidx.core:core-splashscreen:1.2.0`, téma `Theme.MeteoDenik.Starting`
  (pozadí, ikona, 500 ms, potom `Theme.MeteoDenik`) je nastavené jen na `MainActivity`.
  `installSplashScreen()` se volá před `super.onCreate()` a splash zůstane, dokud z Roomu nepřijde
  první seznam měst (`repository.sledujMesta().first()`), takže po něm nebliká prázdná obrazovka.
- Verze: `versionCode = 1`, `versionName = "1.0.0"`. V aplikaci ji ukazuje `VerzeAplikace`:
  release `MeteoDeník 1.0.0 (1)`, debug `MeteoDeník 1.0.0-debug (1)`.

Snímky z release buildu: ![](lekce-14-splash.png) ![](lekce-14-ikona.png)
