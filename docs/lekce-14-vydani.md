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
