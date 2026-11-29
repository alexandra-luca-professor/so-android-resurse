# Laborator 8 — Organizarea aplicației

Lucrați în același proiect. Codul de mai jos se aplică peste **Laboratorul 7 rezolvat**: jocul are record și viteză salvate (Lab 6), iar fiecare partidă terminată se salvează în Room și apare în Istoric (Lab 7).

**Ce obțineți:** jocul arată și se comportă **exact ca la Laboratorul 7**. Nu adăugăm nicio funcție nouă. Schimbăm doar **locul în care stă codul**, ca fiecare clasă să aibă o singură treabă.

## De ce reorganizăm codul

De la un laborator la altul am tot adăugat cod în aceleași clase:

- `BoardView` desena tabla, **dar** ținea și modelul jocului (`GameState`) și răspundea la întrebări precum „care e scorul?” sau „s-a terminat jocul?”.
- `HistoryActivity` era ecranul, **dar** conținea și lista, citirea din Room, mesajele și butonul de reîncercare.

Codul mergea, dar o clasă care desenează nu ar trebui să știe regulile jocului. E ca o cameră în care am tot pus lucruri fără să facem ordine: totul e acolo, dar greu de găsit.

Azi facem ordine. Regula după care împărțim codul este simplă: **fiecare schimbare are un singur loc.**

| Dacă vrem să schimbăm… | Mergem în… |
|---|---|
| culoarea șarpelui | `BoardView` |
| ce se întâmplă când șarpele lovește peretele | `GameEngine` |
| cum arată sau ce mesaj are istoricul | `HistoryFragment` și `fragment_history.xml` |
| ce salvăm după o partidă | `GameActivity` și Room |

Avantajul se vede la **Laboratorul 9**: regulile stau într-o clasă fără Android, deci le putem testa cu JUnit direct pe calculator, fără emulator.

## Arhitectura, pe scurt

Aplicația are trei părți:

- **Ecranul** — ce vede utilizatorul: `GameActivity`, `BoardView`, `HistoryActivity`, `HistoryFragment`.
- **Regulile** — ce se întâmplă în joc: `GameEngine`.
- **Datele** — ce păstrăm după ce închidem aplicația: Room (istoricul) și `GamePrefs` (recordul și viteza).

Cine cu cine vorbește în timpul jocului:

```
Apăsați un buton  →  GameActivity  →  engine.requestDirection()      (se schimbă doar direcția)

La fiecare tick   →  GameLoop  →  GameActivity  →  engine.update()    (GameEngine mută șarpele și verifică regulile)
                                               →  boardView.invalidate()  →  onDraw()  (BoardView citește engine și desenează)

Final de partidă  →  GameActivity  →  GamePrefs (record)  și  Room (istoric)
```

Pe scurt: **GameActivity coordonează, GameEngine decide, BoardView desenează.**

**Pe înțeles — un meci de fotbal:**

- `GameEngine` este **arbitrul**: știe regulile, decide când e gol sau când s-a terminat meciul. Nu filmează nimic.
- `BoardView` este **camera TV**: arată ce se întâmplă pe teren, dar nu decide nimic. Dacă vrem altă culoare la imagine, schimbăm camera, nu arbitrul.
- `GameActivity` este **organizatorul**: pornește meciul, îi transmite arbitrului ce cer jucătorii (butoanele), îi spune camerei să filmeze din nou după fiecare fază și trece scorul final în clasament (Room).
- `HistoryFragment` este **panoul cu clasamentul**: o bucată separată, pe care o putem agăța în orice sală.

Dacă arbitrul ar și filma, iar camera ar și da fluierul, nimeni n-ar mai ști cine răspunde de ce. Exact asta făcea `BoardView` până la Lab 7.

Cine cu cine vorbește în istoric:

```
HistoryActivity  (titlu + buton Înapoi)
   └── FragmentContainerView  →  HistoryFragment  (listă, mesaj, Reîncearcă)
                                    └── GameDatabase.IO  →  dao.getAll()  →  Room
```

La Laboratorul 7 aveam X, acum avem Y:

| Ce | La Lab 7 | La Lab 8 |
|---|---|---|
| Cine creează modelul | `BoardView`: `new GameState(COLS, ROWS)` | `GameActivity`: `new GameEngine(BoardView.COLS, BoardView.ROWS)` |
| Butoanele de direcție | `boardView.changeDirection(0, -1)` | `engine.requestDirection(0, -1)` |
| Un pas din buclă | `boardView.updateGame()` | `engine.update(); boardView.invalidate();` |
| Scorul și statusul | `boardView.getScore()`, `boardView.getStatus()` | `engine.getScore()`, `engine.getStatus()` |
| S-a terminat jocul | `boardView.isGameOver()` | `engine.isGameOver()` |
| Restart | `boardView.restartGame()` | `engine.reset(); boardView.invalidate();` |
| Istoricul | lista direct în `HistoryActivity` | lista în `HistoryFragment` |
| Căutarea elementelor | `findViewById(...)` | în fragment: `view.findViewById(...)` |
| TAG | `Lab07` | `Lab08` |

## Cuvinte noi

| Cuvânt | Ce înseamnă tehnic | Pe înțeles |
|---|---|---|
| refactorizare | Schimbăm structura codului fără să schimbăm comportamentul. Lucrăm în pași mici și rulăm aplicația după fiecare pas. | Rearanjăm dulapul: hainele rămân aceleași, doar le găsim mai ușor. |
| `GameEngine` | Clasa cu regulile jocului, fosta `GameState`. Are doar importuri din `java.util`, niciun `android`, deci rulează și pe calculator, fără telefon. | Arbitrul: decide, nu filmează. |
| model unic | Un singur obiect `GameEngine`, creat în `GameActivity` și trimis tablei prin `setEngine()`. Tabla primește o **referință** la același obiect, nu o copie. | Un singur arbitru pe teren. Doi arbitri ar da decizii diferite. |
| `invalidate()` | Marchează View-ul ca „de redesenat”. Android apelează `onDraw()` la următorul cadru, nu imediat. | Ridici mâna și ceri o poză nouă; fotograful o face când e gata. |
| `requestDirection()` | Salvează doar noua direcție (`dx`, `dy`); mutarea se face în `update()`, la tick. Ignoră întoarcerea în sens opus și acceptă o singură schimbare de direcție pe tick. | Întorci volanul; mașina se mișcă abia când apeși accelerația. |
| Fragment | Clasă din `androidx.fragment.app`: o bucată de ecran cu layout și lifecycle propriu, găzduită de o activitate. | O piesă de Lego pe care o poți pune în mai multe construcții. |
| `FragmentContainerView` | Un `View` din layout-ul activității în care stă fragmentul. Atributul `android:name` conține numele complet al clasei, iar Android creează singur fragmentul când încarcă layout-ul, în `setContentView()`. | Un cui bătut în perete, cu o etichetă care spune ce tablou se agață acolo. |
| View-ul fragmentului | Ce afișează fragmentul: lista, butonul, mesajul. Are un lifecycle separat: poate fi distrus cât timp obiectul fragment încă există (de exemplu când fragmentul e pus în spate, pe back stack). La rotire se recreează și activitatea, și fragmentul. | Chiriașul și mobila: mobila poate fi scoasă din cameră, iar chiriașul încă locuiește acolo. |
| `onViewCreated()` | Primul moment în care View-ul există. Aici luăm elementele cu `view.findViewById()` și pornim citirea. | Mobila a fost adusă; acum putem aranja lucrurile pe ea. |
| `onDestroyView()` | View-ul dispare. După acest moment nu mai atingem lista sau butoanele. | Mobila a fost scoasă; nu mai punem nimic pe masă. |
| `requireContext()` | Contextul fragmentului (vine de la activitatea gazdă). Aruncă eroare dacă fragmentul nu e atașat, în loc să dea `null`. Într-o activitate scriam `this`. | Adresa casei în care stă chiriașul. |
| firul principal (UI) | Singurul fir care desenează ecranul și primește apăsările. Dacă îl blocăm câteva secunde, Android afișează „Aplicația nu răspunde” (ANR). De aceea Room refuză interogările pe firul principal. | Un singur casier la ghișeu. |
| fir de lucru (`GameDatabase.IO`) | Un fir separat pentru operații lente, cum e citirea din Room. | Un coleg trimis la arhivă, ca la ghișeu coada să meargă mai departe. |
| `runOnUiThread()` | Apelat din alt fir, pune o bucată de cod în coada firului principal, care o rulează când ajunge la ea. Așa modificăm ecranul după o citire din fundal. | Colegul se întoarce din arhivă și îi dă hârtia casierului. |

## Cum luați fișierele

Din terminalul proiectului:

```
cd ../so-android-resurse
git pull
```

Fișierele sunt în `so-android-resurse/laboratoare/lab08/starter`. După `git pull`, închideți terminalul și deschideți unul nou, în proiectul vostru.

## Fișiere noi

| Fișier | Unde îl puneți |
|---|---|
| `java/HistoryFragment.java` | pachetul vostru, în `kotlin+java` |
| `res/layout/fragment_history.xml` | `app/src/main/res/layout/` |

În `HistoryFragment.java` schimbați prima linie cu pachetul vostru.

Restul laboratorului înseamnă modificări în fișierele voastre: `GameState`, `BoardView`, `GameActivity`, `GameResultAdapter`, `HistoryActivity` și `activity_history.xml`. Faceți pașii **în ordine** și rulați aplicația acolo unde scrie.

## Pasul 1. Tag-ul

În toate clasele care au `TAG`, schimbați în:

```java
private static final String TAG = "Lab08";
```

## Pasul 2. `GameState` devine `GameEngine`

Nu redenumiți fișierul de mână. În Android Studio:

1. Deschideți `GameState.java`.
2. Click pe numele clasei, `GameState`, din linia `public final class GameState`.
3. **Refactor → Rename** (sau `Shift+F6`), scrieți `GameEngine`, apăsați Enter.

Android Studio schimbă numele peste tot: în fișier, în constructor, în `BoardView`, `GameActivity` și `GameResultAdapter` (`GameState.Status` devine `GameEngine.Status`).

Deasupra clasei adăugați comentariul:

```java
// GameEngine = regulile jocului: pozitii, hrana, scor, coliziuni si final.
// Laboratorul 8: este singura clasa care decide ce se intampla in joc.
// Nu contine cod de desenare si nu foloseste clase Android, deci poate fi
// testata fara emulator. BoardView doar o deseneaza, GameActivity o actualizeaza.
public final class GameEngine {
```

După `getStatus()` adăugați metoda:

```java
// Partida s-a terminat, prin pierdere sau prin victorie.
public boolean isGameOver() {
    return status != Status.RUNNING;
}
```

Verificați importurile de sus: trebuie să fie doar din `java.util`. Dacă apare un import `android...`, regula respectivă nu e la locul ei.

**De ce contează:** o clasă fără `android` se compilează și rulează cu Java simplu, pe calculator. La Lab 9 vom scrie teste JUnit de felul: „capul e pe coloana 9 și merge la dreapta, deci statusul trebuie să fie `GAME_OVER`”. Testul nu are nevoie de emulator, de ecran sau de desen: doar de numere.

**Rulați aplicația.** Jocul trebuie să meargă exact ca înainte.

## Pasul 3. `BoardView.java` — doar desenează

Înlocuiți câmpul:

```java
private final GameEngine state = new GameEngine(COLS, ROWS);
```

cu:

```java
// Laboratorul 8: BoardView nu mai creeaza modelul. Il primeste de la
// GameActivity prin setEngine() si doar il deseneaza.
private GameEngine engine;
```

În tot fișierul, `state.` devine `engine.`: **Ctrl+R** (Replace), căutați `state.`, înlocuiți cu `engine.`, **Replace All**.

În `onDraw()`, prima verificare devine:

```java
if (cellSize <= 0f || engine == null) {
    return;
}
```

`engine` e `null` până când `GameActivity` îl trimite, așa că nu desenăm nimic până atunci.

La finalul clasei **ștergeți** metodele `updateGame()`, `restartGame()`, `getScore()`, `getStatus()`, `isGameOver()` și `changeDirection()`. În locul lor adăugați:

```java
// Primim modelul de desenat si cerem prima desenare.
public void setEngine(GameEngine engine) {
    this.engine = engine;
    invalidate();
}
```

**Pe înțeles:** camera nu mai ține fluierul. Primește o singură dată arbitrul (`setEngine`) și, de câte ori i se cere, se uită la el și filmează (`onDraw`).

Acum `GameActivity` va avea erori: apelează metode care nu mai există în `BoardView`. E normal; le reparăm la pasul următor. Erorile sunt chiar lista locurilor pe care trebuie să le schimbăm.

## Pasul 4. `GameActivity.java` — coordonează jocul

Lângă `private BoardView boardView;` adăugați:

```java
private GameEngine engine;
```

În `onCreate()`, imediat după `boardView = findViewById(R.id.boardView);`:

```java
// Laboratorul 8: activitatea creeaza modelul si il da tablei doar pentru desenare.
engine = new GameEngine(BoardView.COLS, BoardView.ROWS);
boardView.setEngine(engine);
```

Există **un singur** `GameEngine` în tot jocul. În Java, `boardView.setEngine(engine)` trimite o **referință**: tabla și activitatea se uită la același obiect din memorie, nu la două copii. Când activitatea apelează `engine.update()`, tabla desenează noile poziții la următorul `onDraw()`.

Butoanele de direcție vorbesc direct cu motorul:

```java
buttonUp.setOnClickListener(v -> engine.requestDirection(0, -1));
buttonDown.setOnClickListener(v -> engine.requestDirection(0, 1));
buttonLeft.setOnClickListener(v -> engine.requestDirection(-1, 0));
buttonRight.setOnClickListener(v -> engine.requestDirection(1, 0));
```

Butonul nu mută șarpele. Doar cere direcția; mutarea are loc la următorul tick.

În `new GameLoop(...)`, înlocuiți linia `boardView.updateGame();` cu două linii, astfel încât începutul pasului să arate așa:

```java
engine.update();
boardView.invalidate();
refreshGameUi();
```

Restul codului din buclă (sunetul, finalul, salvarea) rămâne cum era.

`engine.update()` mută șarpele și verifică regulile. `boardView.invalidate()` îi spune lui Android că tabla trebuie redesenată, iar Android apelează `onDraw()`.

În `restartGame()`, `boardView.restartGame();` devine:

```java
engine.reset();
boardView.invalidate();
```

Peste tot în rest, **Ctrl+R** în `GameActivity.java`:

| Căutați | Înlocuiți cu |
|---|---|
| `boardView.getScore()` | `engine.getScore()` |
| `boardView.getStatus()` | `engine.getStatus()` |
| `boardView.isGameOver()` | `engine.isGameOver()` |

La final, în `GameActivity` singurele apeluri pe `boardView` sunt `findViewById`, `setEngine(engine)` și `invalidate()`.

**Rulați aplicația.** Jucați o partidă: mișcare, scor, record, dialog de final, Restart. Totul trebuie să meargă ca la Lab 7.

## Pasul 5. `fragment_history.xml` — layout-ul fragmentului

Copiați `res/layout/fragment_history.xml` din starter. Conține exact elementele care erau în `activity_history.xml` la Lab 7: `textHistoryStatus`, `buttonHistoryRetry` și `listHistory`. Istoricul arată la fel; doar elementele s-au mutat.

## Pasul 6. `HistoryFragment.java` — istoricul ca fragment

Copiați `java/HistoryFragment.java` din starter și schimbați pachetul. Codul este cel din `HistoryActivity` de la Lab 7, mutat. Ce e diferit într-un fragment:

```java
public HistoryFragment() {
    super(R.layout.fragment_history);
}
```

Constructorul spune ce layout încarcă fragmentul.

```java
@Override
public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    list = view.findViewById(R.id.listHistory);
    ...
}
```

În `onViewCreated()` layout-ul e gata. Elementele le căutăm **în View-ul fragmentului**: `view.findViewById(...)`. Unde în activitate scriam `this`, aici scriem `requireContext()`.

```java
GameDatabase.IO.execute(() -> {
    List<GameResult> results = dao.getAll();
    runOnUi(() -> showResults(results));
});
```

Ca la Lab 7: citim din Room pe firul de lucru, apoi ne întoarcem pe firul principal, singurul care poate modifica ecranul. Un fragment nu are `runOnUiThread()`, așa că `runOnUi()` îl folosește pe al activității, prin `getActivity()`.

```java
private boolean viewGone() {
    return !isAdded() || getView() == null;
}
```

Citirea se poate termina după ce utilizatorul a ieșit din istoric. Atunci View-ul nu mai există și nu mai afișăm nimic. La Lab 7, în activitate, verificam `isFinishing() || isDestroyed()`; aceasta este varianta pentru fragment.

## Pasul 7. `activity_history.xml` — locul fragmentului

**Ștergeți** din `activity_history.xml` elementele `TextView` (`textHistoryStatus`), `Button` (`buttonHistoryRetry`) și `RecyclerView` (`listHistory`). În locul lor, între titlu și butonul Înapoi, puneți:

```xml
<!-- Laboratorul 8: locul in care Android pune HistoryFragment. -->
<androidx.fragment.app.FragmentContainerView
    android:id="@+id/historyFragmentContainer"
    android:name="ro.so.android.numeprenume.HistoryFragment"
    android:layout_width="match_parent"
    android:layout_height="0dp"
    android:layout_weight="1" />
```

În `android:name` puneți pachetul vostru, urmat de `.HistoryFragment`. Fragmentul **nu** se scrie în `AndroidManifest.xml`; acolo rămân doar activitățile.

**Cum funcționează:** când `HistoryActivity` apelează `setContentView(R.layout.activity_history)`, Android citește XML-ul, găsește `FragmentContainerView`, citește `android:name`, creează un obiect `HistoryFragment` și îl pune în acel loc. Nu scriem noi `new HistoryFragment()`.

**Diferența față de Intent (Lab 2):** cu `Intent` deschideam o **activitate nouă**, adică un ecran întreg. Fragmentul nu deschide nimic: e o bucată din **aceeași** activitate.

## Pasul 8. `HistoryActivity.java` — doar gazdă

Activitatea păstrează doar ce ține de ecranul întreg: `EdgeToEdge`, insets, butonul Înapoi și logurile de lifecycle.

**Ștergeți**:

- câmpurile `dao`, `adapter`, `list`, `textStatus`, `buttonRetry`;
- din `onCreate()`: `GameDatabase.getInstance(...)`, cele trei `findViewById` pentru listă, mesaj și Reîncearcă, configurarea adapterului și a `LayoutManager`-ului, `buttonRetry.setOnClickListener(...)` și apelul `loadHistory()`;
- metodele `loadHistory()`, `showLoading()`, `showResults()` și `showError()`;
- importurile rămase gri (nefolosite): **Code → Optimize Imports** (`Ctrl+Alt+O`) le scoate singur.

Faceți pașii 7 și 8 împreună și rulați abia după pasul 8. Între ei, `HistoryActivity` încă are codul vechi pentru o listă care s-a mutat în fragment.

În locul codului șters din `onCreate()` puteți lăsa comentariul:

```java
// Laboratorul 8: lista nu mai este aici. Este in HistoryFragment, pe care
// Android il creeaza singur din FragmentContainerView (activity_history.xml).
```

**Rulați aplicația** și deschideți Istoricul. Trebuie să vedeți partidele de la Lab 7.

## Verificare în Logcat

În Logcat scrieți filtrul `tag:Lab08`. Toate clasele au același TAG, deci vedeți totul într-un singur loc. **Nu ștergeți datele aplicației înainte**: vrem să vedem că partidele vechi se citesc în continuare.

Mai jos sunt doar liniile importante. În capturi, telefonul este în stânga, Logcat în dreapta, iar liniile încadrate cu galben sunt cele la care vă uitați. Printre ele apar și mesajele de lifecycle (`onCreate`, `onStart`, `onResume`, `onPause`, `onStop`), ca la Laboratorul 2. Numerele (scorul, `rowId`, câte partide aveți, ora) vor fi altele la voi.

**1. Jucați o partidă și pierdeți-o.**

```
START
TICK 1, interval=300 ms
TICK 2, interval=300 ms
...
STOP
FINAL: GAME_OVER, scor=0
SALVARE programata: 5f1c..., scor=0
SALVARE confirmata: rowId=8
```

![Game Over și liniile din Logcat](img/logcat-1-partida.png)

`TICK` = un pas al buclei: `GameActivity` apelează `engine.update()`. `FINAL: GAME_OVER` vine din `GameEngine`: motorul a decis că partida s-a terminat. `SALVARE` vine din `GameActivity`, care salvează rezultatul în Room. Dacă ați bătut recordul, apare și `RECORD NOU: ...`.

**2. Apăsați Restart.**

```
RESTART
STOP
RUNDA NOUA: 8a2e...
START
```

![Restart și liniile din Logcat](img/logcat-2-restart.png)

Rundă nouă înseamnă alt `roundId`, deci partida veche nu se suprascrie. `TICK` continuă numerotarea (7, 8, …), pentru că numărătoarea din `GameLoop` nu se resetează la Restart.

**3. Mergeți în meniu și deschideți Istoricul.**

```
Deschidem HistoryActivity
HistoryActivity onCreate
HistoryFragment onViewCreated
ISTORIC citit: 9 partide
```

![Istoricul și liniile din Logcat](img/logcat-3-istoric.png)

Asta e diferența față de Lab 7: lista vine acum din **HistoryFragment**. Rețineți numărul de partide.

**4. Rotiți telefonul cât timp Istoricul e deschis** (în emulator, butonul de rotire din bara de sus a emulatorului).

```
HistoryFragment onDestroyView
HistoryActivity onDestroy
HistoryActivity onCreate
HistoryFragment onViewCreated
ISTORIC citit: 9 partide
```

![Rotirea și liniile din Logcat](img/logcat-4-rotire.png)

La rotire se schimbă configurația ecranului (lățimea devine înălțime), așa că Android distruge activitatea și o creează din nou, iar odată cu ea și fragmentul. View-ul vechi dispare (`onDestroyView`), apare unul nou (`onViewCreated`), iar lista se citește din nou din Room. Datele nu se pierd, pentru că stau în baza de date, nu în ecran. **Numărul de partide trebuie să fie același.** Nu am jucat nimic nou, deci nu apar dubluri.

**5. Apăsați Înapoi la meniu.**

```
Inchidem HistoryActivity
HistoryFragment onDestroyView
```

![Înapoi la meniu și liniile din Logcat](img/logcat-5-inapoi.png)

Ordinea exactă a liniilor poate varia puțin, pentru că citirea din Room se termină pe alt fir. `ISTORIC citit` apare mereu după `HistoryFragment onViewCreated`.

## În jocul vostru

Faceți aceeași organizare în proiectul vostru:

- **Regulile jocului** (mișcare, coliziuni, scor, final) într-o clasă separată, fără niciun import `android`. Numele poate fi altul decât `GameEngine`.
- **View-ul de joc** doar desenează ce citește din acea clasă. Nu ține reguli și nu își creează singur modelul.
- **Activitatea de joc** creează modelul, îl dă View-ului și apelează pasul jocului în buclă.
- **Istoricul** (sau alt ecran cu listă) într-un Fragment, găzduit de o activitate prin `FragmentContainerView`.

## Greșeli frecvente

| Greșeală | Ce se întâmplă | Ce faceți |
|---|---|---|
| Reguli lăsate în `BoardView` | desenul se amestecă cu logica | mutați regula în `GameEngine` |
| Import `android...` în `GameEngine` | nu se mai poate testa fără emulator (Lab 9) | scoateți `Log`, `Context`, `Canvas` din motor |
| `BoardView` își creează propriul `GameEngine` | două jocuri diferite: tabla desenează altceva decât ce se întâmplă | un singur `engine`, creat în `GameActivity`, trimis prin `setEngine()` |
| Tabla rămâne goală | `setEngine(engine)` lipsește sau e apelat pe alt obiect | verificați pasul 4 |
| `findViewById(...)` direct în fragment | eroare de compilare | `view.findViewById(...)` în `onViewCreated()` |
| Aplicația se oprește la deschiderea Istoricului | `android:name` are alt pachet decât al vostru | puneți pachetul vostru + `.HistoryFragment` |
| Rezultatul citirii e afișat după ce ați ieșit din istoric | codul lucrează cu un ecran care nu mai există și poate da eroare | verificați `viewGone()` înainte de afișare |
| Ați creat fișiere noi, dar apelurile au rămas pe `boardView` | refactorizare doar aparentă | `GameActivity` vorbește cu `engine`, nu cu `boardView` |

## Predare

Faceți câte un commit după fiecare pas mare, de exemplu:

```
git add .
git commit -m "Lab 8: GameEngine separat de BoardView"
git add .
git commit -m "Lab 8: istoricul in HistoryFragment"
git push
git tag lab-08
git push origin lab-08
```
