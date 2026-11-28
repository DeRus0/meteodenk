# Lekce 11: síť a REST API

## 11.1 Skutečná data z Open-Meteo

Kontrola API před psaním kódu:

```
curl.exe "https://api.open-meteo.com/v1/forecast?latitude=49.2265&longitude=17.6683&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&timezone=auto"
```

Po spuštění aplikace odešla pro každé město jedna žádost, všechny s kódem 200
(výpis z Logcatu, `HttpLoggingInterceptor` v úrovni BASIC jen pro debug build):

```
--> GET https://api.open-meteo.com/v1/forecast?latitude=49.8209&longitude=18.2625&current=...&timezone=auto
--> GET https://api.open-meteo.com/v1/forecast?latitude=49.2265&longitude=17.6683&current=...&timezone=auto
--> GET https://api.open-meteo.com/v1/forecast?latitude=49.1951&longitude=16.6068&current=...&timezone=auto
<-- 200 OK https://api.open-meteo.com/v1/forecast?latitude=49.1951&longitude=16.6068... (238ms, unknown-length body)
<-- 200 OK https://api.open-meteo.com/v1/forecast?latitude=49.2265&longitude=17.6683... (242ms, unknown-length body)
<-- 200 OK https://api.open-meteo.com/v1/forecast?latitude=49.8209&longitude=18.2625... (242ms, unknown-length body)
```

Všechny tři žádosti běží souběžně (`async` v `MestaViewModel.obnov`), proto přišly odpovědi skoro najednou.

Po otevření detailu Zlína nepřišla žádná další žádost, data se vzala z cache v `MeteoRepositoryImpl`
(platí 10 minut).

Seznam pak ukazoval například `Zlín · 0,0 °C · sníh` a detail vlhkost, vítr a čas měření.

Přidání města podle názvu jde přes geokódování Open-Meteo
(`https://geocoding-api.open-meteo.com/v1/search?name=Olomouc&count=5&language=cs&format=json`),
bere se první výsledek.
