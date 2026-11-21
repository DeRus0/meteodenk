# Dekompilační protokol (lekce 04, cvičení 4.1)

Soubor: `app/src/main/java/cz/utb/meteodenik/cv04/pitva/Pitva.kt`

Postup: Build > Assemble Project, potom Tools > Kotlin > Show Kotlin Bytecode > Decompile.
Signatury jsem ověřil i přes `javap -p` na zkompilovaných třídách.

| Konstrukce | Co jsem napsal | Vygenerovaná signatura | Řádků v Javě (cca) |
|---|---|---|---|
| data class | `data class Zapis(val mesto: String, val teplota: Double, val poznamka: String = "")` | `getMesto()`, `getTeplota()`, `getPoznamka()`, `component1..3()`, `copy(...)`, `copy$default(...)`, `toString()`, `hashCode()`, `equals(Object)`, navíc konstruktor `Zapis(String, double, String, int, DefaultConstructorMarker)` | 80 |
| object | `object Prevody` s `const val ABSOLUTNI_NULA` | `public static final Prevody INSTANCE`, `public static final double ABSOLUTNI_NULA`, `private Prevody()` | 20 |
| extension funkce | `fun Double.zaokrouhlenoNaDesetiny()` | `public static final double zaokrouhlenoNaDesetiny(double)` ve třídě `PitvaKt` | 5 |
| lambda jako parametr | `fun prumer(zapisy, vyber: (Zapis) -> Double)` | `prumer(List<Zapis>, Function1<? super Zapis, Double>)` | 15 |
| suspend funkce | `suspend fun nactiPoZdrzeni(zapisy)` | `Object nactiPoZdrzeni(List<Zapis>, Continuation<? super List<Zapis>>)` + třída `PitvaKt$nactiPoZdrzeni$1` s polem `label` | 40 |

## Odpovědi

**1. Kolik kódu ušetří data class?**
Jeden řádek v Kotlinu odpovídá zhruba osmdesáti řádkům v Javě. Kompilátor sám dopíše gettery, `equals`, `hashCode`, `toString`, `copy` a funkce `componentN` pro destrukturování. V Javě bych to musel psát ručně a hlavně udržovat, když přidám nové pole.

**2. Jak funguje výchozí hodnota parametru?**
Java výchozí parametry nezná, proto vznikne druhý konstruktor s parametrem `int` a `DefaultConstructorMarker`. Číslo `int` je bitová maska, která říká, které parametry nebyly zadané a mají dostat výchozí hodnotu. Stejně funguje `copy$default`.

**3. Co je object po kompilaci?**
Obyčejná třída se soukromým konstruktorem a statickým polem `INSTANCE`, které se vytvoří při načtení třídy. Je to tedy singleton bez práce navíc. `const val` se stane statickou konstantou a kompilátor ji vkládá přímo do míst, kde se používá.

**4. Je extension funkce opravdu součástí třídy Double?**
Není. Je to statická metoda ve třídě `PitvaKt`, která dostane číslo jako první parametr. Proto nemá přístup k soukromým členům a nedá se přepsat v potomkovi. Volání `21.37.zaokrouhlenoNaDesetiny()` je jen hezčí zápis.

**5. Co udělá kompilátor ze suspend funkce?**
Přidá poslední parametr `Continuation` a návratový typ změní na `Object`. Tělo funkce rozdělí na stavový automat se `switch` podle pole `label`, takže funkce se může v místě `delay` přerušit a později pokračovat. Návratová hodnota `COROUTINE_SUSPENDED` říká, že funkce ještě neskončila.
