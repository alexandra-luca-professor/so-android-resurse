# Laborator 9 — Teste și debugging

Lucrați în același proiect. Codul de mai jos se aplică peste **Laboratorul 8 rezolvat**: regulile jocului sunt în `GameEngine`, o clasă fără nimic din Android, iar istoricul este în `HistoryFragment`.

**Ce obțineți:** jocul rămâne la fel. În plus, aveți **teste automate**: cod care verifică singur regulile jocului, în câteva milisecunde, fără să porniți emulatorul și fără să jucați. Învățați și să găsiți o greșeală cu **debuggerul** din Android Studio.

## De ce scriem teste

Până acum, ca să vedem dacă jocul merge, îl porneam pe emulator și jucam. Dacă schimbam o regulă, trebuia să jucăm din nou, ca să vedem dacă n-am stricat altceva. E lent și e ușor să scăpăm ceva.

Un **test automat** face asta în locul nostru: pregătește o situație, apelează codul real și verifică rezultatul. Îl rulați cu un click, de câte ori vreți.

**Pe înțeles:** un test e ca o listă de verificare la mașină înainte de drum: frâne, lumini, presiunea în roți. O parcurgi de fiecare dată, la fel, și afli imediat dacă ceva nu e în regulă.

Aici se vede de ce am separat regulile la **Laboratorul 8**. `GameEngine` nu folosește nimic din Android, deci rulează ca un program Java obișnuit, direct pe calculator. Dacă regulile ar fi rămas în `GameActivity` sau `BoardView`, n-am putea să le testăm fără telefon.

## Două feluri de teste

| | Teste locale | Teste instrumentate |
|---|---|---|
| Unde stau | `app/src/test/java` | `app/src/androidTest/java` |
| Unde rulează | pe calculator (JVM) | pe emulator sau telefon |
| Cât durează | milisecunde | zeci de secunde |
| Ce testăm | reguli în Java simplu | ecrane, butoane, activități |
| În Snake | `GameEngineTest` | `MainActivityTest` |

**Pe înțeles:** testul local e ca un calcul pe hârtie; testul instrumentat e ca o probă practică pe teren. Pe primul îl faci des și repede, pe al doilea mai rar.

## Cuvinte noi

| Cuvânt | Ce înseamnă tehnic | Pe înțeles |
|---|---|---|
| JUnit | Biblioteca Java cu care scriem testele. Folosim JUnit 4, care e deja în proiect. | Formularul de verificare. |
| `@Test` | Adnotare care marchează o metodă ca test. JUnit rulează toate metodele marcate. | „Aceasta e o verificare.” |
| `@Before` | Metoda marcată rulează **înaintea fiecărui** test. La noi creează un `GameEngine` nou. | Fiecare verificare începe de la zero, cu o mașină „curată”. |
| Arrange – Act – Assert | Cele trei părți ale unui test: pregătim situația, apelăm codul real, verificăm rezultatul. | Pui mâncarea în farfurie, guști, spui dacă e bună. |
| aserție | `assertTrue(x)`, `assertFalse(x)`, `assertEquals(așteptat, obținut)`. Dacă nu se potrivește, testul pică. | Bifa sau X-ul de pe listă. |
| caz-limită | Valoarea exact la margine, unde regula trece de la permis la interzis. Pentru 10 coloane: 0 și 9 sunt valide, -1 și 10 nu. | Gardul dintre curtea ta și a vecinului: acolo apar certurile. |
| test determinist | Dă mereu același rezultat. Nu depinde de noroc, oră sau ordinea testelor. | Cântarul care arată același lucru de fiecare dată. |
| off-by-one | Greșeală cu o unitate la o limită, de exemplu `<=` în loc de `<`. | Numeri treptele și greșești cu una. |
| test de regresie | Test păstrat după ce ai reparat o greșeală, ca s-o prindă dacă reapare. | Alarma pusă după ce ți-a intrat cineva în casă. |
| breakpoint | Punct roșu lângă o linie. Când programul ajunge acolo, se oprește. | Butonul de pauză la un film. |
| Debug | Rulare în care programul se oprește la breakpoint-uri. **Run** le ignoră. | Filmul cu pauze în care te uiți la detalii. |
| Variables / Watches | Valorile variabilelor în momentul opririi / expresii alese de voi, cu valoarea lor. | Te uiți la tabloul de bord când mașina e oprită. |
| Espresso | Bibliotecă pentru teste pe interfață: găsește un element, apasă, verifică. | Un robot care apasă butoanele în locul vostru. |

## Cum luați fișierele

Din terminalul proiectului:

```
cd ../so-android-resurse
git pull
```

Fișierele sunt în `so-android-resurse/laboratoare/lab09/starter`. După `git pull`, închideți terminalul și deschideți unul nou, în proiectul vostru.

| Fișier din starter | Unde îl puneți |
|---|---|
| `java/test/GameEngineTest.java` | `app/src/test/java/ro/so/android/numeprenume/` |
| `java/androidTest/MainActivityTest.java` | `app/src/androidTest/java/ro/so/android/numeprenume/` |

În ambele fișiere schimbați prima linie cu pachetul vostru.

## Pasul 1. Tag-ul

În toate clasele care au `TAG`, schimbați în:

```java
private static final String TAG = "Lab09";
```

## Pasul 2. `GameEngine.java` — regula marginii, separată

Regula pentru marginea tablei stătea direct în `update()`. O mutăm într-o metodă separată, ca s-o putem testa singură.

Deasupra lui `requestDirection()` adăugați:

```java
// Laboratorul 9: regula pentru margine, separata ca sa o putem testa direct.
// O celula e pe tabla daca 0 <= col < cols si 0 <= row < rows.
public static boolean isInside(int col, int row, int cols, int rows) {
    return col >= 0 && col < cols
            && row >= 0 && row < rows;
}
```

În `update()`, înlocuiți verificarea peretelui:

```java
if (nextCol < 0 || nextCol >= cols || nextRow < 0 || nextRow >= rows) {
```

cu:

```java
if (!isInside(nextCol, nextRow, cols, rows)) {
```

**Ce înseamnă:**

- Regula e aceeași, doar că acum are un nume și un loc al ei.
- `static` înseamnă că metoda nu are nevoie de un obiect `GameEngine`: o apelăm direct, `GameEngine.isInside(10, 4, 10, 10)`. Nu folosește câmpurile clasei, ci doar ce primește ca parametri.
- `!` înseamnă „nu”: dacă următoarea poziție **nu** e pe tablă, partida se termină.

**Rulați aplicația.** Jocul trebuie să se comporte exact ca înainte.

## Pasul 3. Folderele pentru teste

Dacă în proiect aveți deja `ExampleUnitTest` și `ExampleInstrumentedTest` (create de Android Studio la Lab 1), folderele există. Puneți fișierele noi lângă ele, în același pachet. Pe cele `Example...` le puteți șterge.

Dacă nu le mai aveți:

1. În panoul din stânga, schimbați vederea din **Android** în **Project** (lista de sus).
2. Deschideți `app` → `src`. Click dreapta pe `src` → **New** → **Directory**.
3. Android Studio propune `test/java` și `androidTest/java`. Alegeți `test/java`, apoi repetați pentru `androidTest/java`.
4. Click dreapta pe `test/java` → **New** → **Package** → scrieți pachetul vostru, de exemplu `ro.so.android.numeprenume`. La fel pentru `androidTest/java`.
5. Copiați `GameEngineTest.java` în pachetul din `test`, iar `MainActivityTest.java` în pachetul din `androidTest`.
6. Treceți înapoi la vederea **Android**. În `kotlin+java` apar acum trei pachete: codul aplicației, cel marcat **(androidTest)** și cel marcat **(test)**.

Verificați în `app/build.gradle.kts` că aveți aceste linii (Android Studio le pune singur la crearea proiectului):

```kotlin
testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
```

```kotlin
testImplementation(libs.junit)
androidTestImplementation(libs.ext.junit)
androidTestImplementation(libs.espresso.core)
```

Dacă lipsesc, adăugați-le (prima în `defaultConfig`, celelalte în `dependencies`) și apăsați **Sync Now**.

## Pasul 4. `GameEngineTest.java` — ce face fiecare parte

Deschideți `GameEngineTest.java`. Nu trebuie să scrieți nimic; citiți și înțelegeți.

### `@Before` — pregătirea

```java
@Before
public void setUp() {
    engine = new GameEngine(10, 10);
    engine.food = new Cell(0, 0);
}
```

- Rulează **înaintea fiecărui** test. Fiecare test primește un joc nou, cu șarpele în poziția de start: capul în (4, 4), mergând spre dreapta. Testele nu se influențează între ele.
- A doua linie face testele **deterministe**. Hrana apare la întâmplare, cu `Random`. Dacă ar apărea în fața șarpelui, șarpele ar mânca și rezultatul s-ar schimba de la o rulare la alta. O mutăm în colțul (0, 0), departe de drumul lui. Câmpul `food` este `public`, deci îl putem seta direct.

### Un test simplu: Arrange – Act – Assert

```java
@Test
public void movingRight_turnUp_isAllowed() {
    boolean allowed = engine.requestDirection(0, -1);

    assertTrue(allowed);
}
```

- **Arrange:** situația o pregătește `@Before` (șarpele merge spre dreapta).
- **Act:** cerem direcția în sus: `requestDirection(0, -1)`. Zero = coloana nu se schimbă, minus unu = un rând mai sus.
- **Assert:** `assertTrue` verifică că motorul a acceptat.
- **Numele** spune situația și rezultatul. Când testul pică, știți din nume ce regulă nu mai merge.

`movingRight_turnLeft_isRejected` verifică opusul: întoarcerea spre stânga ar duce șarpele în propriul corp, deci e refuzată (`assertFalse`). `secondTurnInSameStep_isRejected` verifică regula de la Lab 4: o singură schimbare de direcție pe pas.

### Cazuri-limită

```java
@Test
public void columnEqualToWidth_isOutside() {
    assertFalse(GameEngine.isInside(10, 4, 10, 10));
}
```

Greșelile apar de obicei **exact la margine**. Un test cu coloana 5 n-ar prinde nicio greșeală la margine, pentru că 5 e departe de ea. De aceea testăm coloanele 0 și 9 (valide), -1 și 10 (invalide) și rândul 10.

### O partidă întreagă, fără ecran

```java
for (int i = 0; i < 5; i++) {
    engine.update();
}
assertEquals(GameEngine.Status.RUNNING, engine.getStatus());

engine.update();

assertEquals(GameEngine.Status.GAME_OVER, engine.getStatus());
```

Capul pleacă din coloana 4. După 5 pași ajunge în coloana 9, ultima, iar jocul încă merge. Al 6-lea pas l-ar duce în coloana 10, deci partida se termină. E exact ce vedeați în Logcat la Lab 8: `TICK 1` … `TICK 6`, apoi `FINAL: GAME_OVER`. Acum verificăm asta automat.

`assertEquals(așteptat, obținut)`: valoarea **așteptată se scrie prima**. Altfel, mesajul de eroare iese pe dos.

### Restul testelor

| Test | Ce verifică |
|---|---|
| `newGame_isRunningWithScoreZero` | jocul nou: RUNNING, scor 0, șarpe de 3 celule |
| `eatingFood_increasesScoreAndLength` | hrana pusă în fața capului: scor 1, șarpe de 4 celule |
| `afterGameOver_nothingChanges` | după Game Over, `update()` și butoanele nu mai schimbă nimic |
| `reset_startsANewGame` | `reset()` pornește o partidă nouă, ca butonul Restart |

## Pasul 5. Rulați testele locale

Click pe săgeata verde din stânga liniei `public class GameEngineTest` → **Run 'GameEngineTest'**. Emulatorul nu trebuie pornit.

Jos se deschide fereastra **Run**. Trebuie să vedeți **13 tests passed**. Dacă lista din stânga e strânsă, apăsați săgeata de lângă *Test Results*.

![13 teste locale trecute](img/1-teste-verzi.png)

Un test verde înseamnă că situația verificată merge. **Nu** înseamnă că jocul nu are nicio greșeală. De aceea avem mai multe teste, pentru situații diferite.

## Pasul 6. Exercițiu: o greșeală găsită de teste

Acum stricăm intenționat regula, ca să vedem cum o prind testele și cum o găsim cu debuggerul.

### 6.1 Introduceți greșeala

În `GameEngine.isInside()` schimbați `col < cols` în `col <= cols`. Pare o diferență mică, dar pentru coloana 10 rezultatul devine `true`: șarpele poate ieși de pe tablă.

### 6.2 Rulați testele

Rulați din nou `GameEngineTest`. Trebuie să vedeți **2 tests failed, 11 passed**. Click pe `movingRight_hitsWallAfterSixSteps`: în dreapta apare `Expected: GAME_OVER`, `Actual: RUNNING`.

![Două teste picate](img/2-teste-rosii.png)

**Ce înseamnă:** jocul nu s-a mai oprit la perete. Au picat exact testele care ating marginea; celelalte 11 au trecut. Așa se vede de ce testăm cazurile-limită.

Această greșeală se numește **off-by-one**: o limită greșită cu o unitate. E una dintre cele mai dese greșeli în programare, mai ales la liste și tablouri, unde numărarea începe de la 0.

### 6.3 Găsiți cauza cu debuggerul

1. În `GameEngine.java`, la `isInside`, dați click în stânga numărului liniei cu `return`. Apare un **punct roșu**: breakpoint-ul.
2. În `GameEngineTest`, click pe săgeata verde din stânga metodei **`columnEqualToWidth_isOutside`** (nu de lângă clasă) → **Debug**. Dacă porniți Debug pe toată clasa, programul se oprește la fiecare test care apelează `isInside`, inclusiv cu coloana 9, unde nu se vede nicio diferență.
3. Programul se oprește pe linia cu breakpoint. Jos se deschide fereastra **Debug**, iar în **Variables** vedeți `col = 10`, `cols = 10`.
4. Sus în panou e câmpul *Evaluate expression (Enter) or add a watch (Ctrl+Shift+Enter)*. Scrieți `col <= cols` și apăsați **Ctrl+Shift+Enter**. Apoi scrieți `col < cols` și apăsați din nou **Ctrl+Shift+Enter**.

![Debuggerul oprit în isInside](img/3-debugger.png)

`col <= cols` dă `true`, `col < cols` dă `false`. Aici e greșeala: cu `<=`, coloana 10 trece drept validă.

Breakpoint-ul trebuie să fie în **GameEngine**, în `isInside`. Dacă îl puneți în test, programul se oprește înainte să intre în `isInside`, iar Watches afișează *Expression type unknown*, pentru că `col` și `cols` există doar în `isInside`. În acest caz apăsați **Step Into** (F7) ca să intrați în metodă.

Butoanele din bara ferestrei Debug:

| Buton | Ce face |
|---|---|
| Resume (▶ verde, F9) | continuă până la următorul breakpoint sau până la final |
| Step Over (F8) | trece la linia următoare, fără să intre în metodele apelate |
| Step Into (F7) | intră în metoda apelată pe linia curentă |
| Step Out (Shift+F8) | iese din metoda curentă |
| Stop (pătrat roșu) | oprește rularea |

**Pe înțeles:** Logcat (Lab 2) e ca un jurnal pe care îl citești după ce s-a întâmplat totul. Debuggerul e ca butonul de pauză: oprești programul la momentul care te interesează și te uiți la valori în timp ce rulează.

### 6.4 Reparați

1. Apăsați **Resume** sau **Stop**.
2. Scoateți breakpoint-ul: click pe punctul roșu.
3. Puneți înapoi `col < cols`.
4. Rulați `GameEngineTest` cu **Run**. Trebuie să fie din nou **13 tests passed**.

Testele rămân în proiect. Dacă cineva scrie din nou `<=` peste o lună, testele devin roșii imediat: acesta e un **test de regresie**.

**Cum descrieți o greșeală**, ca altcineva s-o poată reproduce: ce ați făcut (`isInside(10, 4, 10, 10)`), ce așteptați (`false`), ce ați obținut (`true`), unde e greșeala (`GameEngine.isInside`, expresia `col <= cols`) și cum ați reparat-o.

## Pasul 7. Testul Espresso pe emulator

Deschideți `MainActivityTest.java` (pachetul **androidTest**).

```java
@Rule
public ActivityScenarioRule<MainActivity> rule =
        new ActivityScenarioRule<>(MainActivity.class);
```

`ActivityScenarioRule` pornește meniul, adică `MainActivity`, înaintea testului.

```java
onView(withId(R.id.buttonStart)).perform(click());

onView(withId(R.id.boardView)).check(matches(isDisplayed()));
```

Espresso lucrează în trei pași:

- `onView(withId(...))` găsește un element pe ecran după id, ca `findViewById`;
- `perform(click())` îl apasă;
- `check(matches(isDisplayed()))` verifică ce s-a întâmplat: tabla jocului, `boardView`, trebuie să fie pe ecran.

Verificăm doar că butonul Start deschide jocul, nu toată partida. Regulile partidei le-am verificat deja în `GameEngineTest`, mult mai repede.

Click pe săgeata verde din stânga `public class MainActivityTest` → **Run**. Android Studio pornește singur emulatorul (durează puțin). Pe emulator se deschide meniul, se apasă singur Start joc și apare tabla. Trebuie să vedeți **1 passed**.

![Testul Espresso trecut](img/4-espresso.png)

Avertismentele roșii `WARNING: sun.misc.Unsafe...` din consolă vin dintr-o bibliotecă folosită de Android Studio. Nu sunt erori și nu au legătură cu codul vostru.

La rularea testului, Android Studio reinstalează aplicația pe emulator. Recordul și istoricul salvate pe emulator se pot șterge. Pe telefonul vostru nu se întâmplă nimic.

## În jocul vostru

- Scrieți teste JUnit în `src/test/java` pentru clasa cu regulile jocului vostru (echivalentul lui `GameEngine`).
- Aveți nevoie de cel puțin **un caz obișnuit** și **un caz-limită**, de exemplu ultima poziție validă și prima invalidă.
- Dacă jocul are ceva aleator (hrană, obstacole, inamici), puneți explicit valoarea în test, ca rezultatul să fie mereu același.
- Pentru Espresso, schimbați `buttonStart` și `boardView` cu id-urile din jocul vostru.

## Greșeli frecvente

| Ce vedeți | Cauza | Ce faceți |
|---|---|---|
| `Method ... not mocked` | clasa cu reguli folosește ceva din Android (de exemplu `Log`), iar testul local rulează pe calculator | scoateți codul Android din clasa cu reguli |
| `cannot find symbol` la `GameEngine` sau `Cell` | pachetul din prima linie a testului nu e al vostru | puneți pachetul vostru |
| testul e în folderul greșit | `GameEngineTest` e în `androidTest` sau invers | locale în `test`, Espresso în `androidTest` |
| un test pică uneori și alteori trece | depinde de `Random` | puneți explicit hrana sau valoarea aleatoare în test |
| Watches: `Expression type unknown` | breakpoint-ul e în test, nu în `isInside` | Step Into (F7) sau mutați breakpoint-ul în `GameEngine` |
| `No views in hierarchy found matching...` | id-ul din `withId` nu există pe ecran | verificați id-ul în layout |
| testul trece cu `assertTrue(true)` | testul nu verifică nimic din joc | verificați un rezultat real al codului |

## Predare

```
git add .
git commit -m "Lab 9: isInside separat in GameEngine"
git add .
git commit -m "Lab 9: teste JUnit si Espresso"
git push
git tag lab-09
git push origin lab-09
```
