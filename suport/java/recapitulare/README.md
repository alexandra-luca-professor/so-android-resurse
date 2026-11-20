# Recapitulare Java: de la cod simplu la OOP

- [Prezentarea (PDF)](Recapitulare_Java_OOP.pdf) · [descarcă PPTX](https://github.com/alexandra-luca-professor/so-android-resurse/raw/main/suport/java/recapitulare/Recapitulare_Java_OOP.pptx)

Prezentarea pornește de la un program de câteva rânduri, calculul factorialului, și ajunge la clasele din Snake. Mai jos găsiți explicațiile pentru fiecare slide, ce apare nou în Java la Laboratoarele 6 și 7 și câteva exerciții cu soluții.

Pentru teoria completă, cu mai multe exemple, aveți [cele 13 lecții de Java](../README.md).

## Cuprins

1. [Același program, scris de trei ori](#1-același-program-scris-de-trei-ori)
2. [Clasă și obiect](#2-clasă-și-obiect)
3. [Câmpuri și constructor](#3-câmpuri-și-constructor)
4. [Încapsulare și acces](#4-încapsulare-și-acces)
5. [Moștenire și suprascriere](#5-moștenire-și-suprascriere)
6. [„Este un” și „are un”](#6-este-un-și-are-un)
7. [final, static și pachete](#7-final-static-și-pachete)
8. [Tipuri și operatori](#8-tipuri-și-operatori)
9. [if, for și switch](#9-if-for-și-switch)
10. [Liste: ArrayList](#10-liste-arraylist)
11. [Cod transmis ca parametru](#11-cod-transmis-ca-parametru)
12. [Ce apare nou la Laboratorul 5](#12-ce-apare-nou-la-laboratorul-5)
13. [Ce apare nou la Laboratoarele 6 și 7](#13-ce-apare-nou-la-laboratoarele-6-și-7)
14. [Exerciții](#14-exerciții)

## 1. Același program, scris de trei ori

*Slide-urile 2–6.* Programul este mereu același: calculăm factorialul unui număr, adică produsul 1 · 2 · 3 · … · n. De exemplu, 5! = 120. Îl scriem de trei ori, de fiecare dată mai bine organizat, și vedem ce problemă rezolvă fiecare pas.

### Pasul 1: totul în `main`

```java
public class Main {
    public static void main(String[] args) {
        int n = 5;
        int rezultat = 1;

        for (int i = 2; i <= n; i++) {
            rezultat = rezultat * i;
        }

        System.out.println(n + "! = " + rezultat);
    }
}
```

- `rezultat` pornește de la 1, pentru că înmulțirea cu 1 nu schimbă nimic.
- Bucla `for` înmulțește pe rând cu 2, 3, 4 și 5.
- `+` între text și număr lipește textul cu numărul. La fel scriem mesajele de `Log` din laborator.

Programul este corect. Problema apare când vrem să calculăm mai multe factoriale.

### Problema: codul copiat

Pentru 3! și 7! am putea copia blocul și schimba numărul. Merge, dar:

- același cod apare de mai multe ori;
- dacă greșim calculul, trebuie să-l reparăm în fiecare copie, și e ușor să uităm una;
- programul crește cu fiecare număr nou.

**Regula:** dacă scrieți același cod de două ori, probabil aveți nevoie de o funcție.

### Pasul 2: o funcție

```java
public class Main {
    static int factorial(int n) {
        int rezultat = 1;
        for (int i = 2; i <= n; i++) {
            rezultat = rezultat * i;
        }
        return rezultat;
    }

    public static void main(String[] args) {
        System.out.println(factorial(3));
        System.out.println(factorial(7));
    }
}
```

În Java, o funcție scrisă într-o clasă se numește **metodă**. Prima ei linie spune totul:

| Parte | Ce înseamnă |
|---|---|
| `int` | tipul valorii întoarse. `void` înseamnă că nu întoarce nimic. |
| `factorial` | numele metodei |
| `int n` | parametrul: valoarea primită |
| `return rezultat;` | trimite rezultatul înapoi, acolo unde metoda a fost apelată |

Calculul există acum o singură dată. Dacă îl reparăm, se repară peste tot.

În Snake avem multe metode. `requestDirection(int newDx, int newDy)` primește doi parametri și întoarce un `boolean`. `updateGame()` nu întoarce nimic, deci are tipul `void`.

`static` înseamnă că metoda aparține clasei, nu unui obiect. O apelăm direct, fără `new`.

### Pasul 3: o clasă

```java
public class Calculator {
    private int calcule = 0;

    public int factorial(int n) {
        calcule++;
        int rezultat = 1;
        for (int i = 2; i <= n; i++) {
            rezultat = rezultat * i;
        }
        return rezultat;
    }

    public int getCalcule() {
        return calcule;
    }
}
```

```java
Calculator c = new Calculator();
c.factorial(3);
c.factorial(7);
System.out.println(c.getCalcule());   // afiseaza 2
```

Acum vrem să știm și câte calcule am făcut. Avem nevoie de o valoare care rămâne între apeluri:

- o **variabilă locală**, scrisă în metodă, dispare după `return`;
- un **câmp**, scris în clasă, rămâne cât timp există obiectul.

De aceea `calcule` este câmp. Așa ajungem la **clasă**: un tip nou care ține împreună date (`calcule`) și operațiile care lucrează cu ele (`factorial`).

- `new Calculator()` creează un obiect. Fiecare obiect are propriul contor.
- Metodele se apelează pe obiect, cu punct: `c.factorial(3)`.
- `factorial` nu mai are `static`, pentru că lucrează cu datele unui obiect anume.
- `calcule` este `private`: din afara clasei nu poate fi modificat direct, doar citit prin `getCalcule()`. Asta se numește **încapsulare** (secțiunea 4).

## 2. Clasă și obiect

*Slide-ul 7.* **Clasa** este planul: spune ce date are fiecare obiect și ce poate face. **Obiectul** este construit după plan, cu valori concrete.

În Snake, clasa `Cell` spune că o celulă are o coloană și un rând. La Laboratorul 3 am creat din ea trei obiecte pentru șarpe: `new Cell(4, 4)`, `new Cell(3, 4)` și `new Cell(2, 4)`. Tot obiecte `Cell` sunt obstacolele și, de la Laboratorul 5, hrana.

`new` creează un obiect nou. Fiecare obiect are valorile lui: dacă schimbăm unul, celelalte rămân la fel.

## 3. Câmpuri și constructor

*Slide-ul 8.*

```java
public final class Cell {
    public final int col;
    public final int row;

    public Cell(int col, int row) {
        this.col = col;
        this.row = row;
    }
}
```

- **Câmpurile** sunt variabilele unui obiect: fiecare `Cell` are `col` și `row`.
- **Constructorul** pregătește obiectul nou. Are exact numele clasei și nu are tip returnat, nici măcar `void`. Rulează automat la `new Cell(4, 4)`.
- **`this`**: parametrii au aceleași nume ca și câmpurile. `this.col` este câmpul obiectului, iar `col` singur este parametrul primit. `this.col = col;` înseamnă „pune valoarea primită în câmpul obiectului”.

Și `GameState()` de la Laboratorul 3 este un constructor: în el am adăugat obstacolele.

## 4. Încapsulare și acces

*Slide-ul 9.* Încapsularea înseamnă că un obiect își protejează datele. Din afară, datele se schimbă doar prin metode care verifică regulile.

```java
private int dx = 1;
private int dy = 0;

public boolean requestDirection(int newDx, int newDy) {
    if (newDx == -dx && newDy == -dy) {
        return false;
    }
    dx = newDx;
    dy = newDy;
    return true;
}
```

În `GameState`, `dx` și `dy` sunt `private`. Singura cale de a le schimba este `requestDirection()`, care refuză sensul opus. Dacă `dx` ar fi `public`, oricine ar putea întoarce șarpele direct în propriul corp.

| Modificator | Cine are acces |
|---|---|
| `private` | doar clasa însăși |
| (nimic) | clasa și pachetul ei |
| `protected` | clasa, pachetul și subclasele |
| `public` | oricine |

`protected` apare la toate metodele de lifecycle: `protected void onCreate(...)`. Le putem suprascrie pentru că `GameActivity` este subclasă a lui `Activity`.

**Regula practică:** câmpurile sunt `private`, iar metodele folosite de alte clase sunt `public`.

## 5. Moștenire și suprascriere

*Slide-ul 10.*

```java
public class GameActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
    }
}
```

| Cuvânt | Ce înseamnă |
|---|---|
| `extends` | **moștenire**: `GameActivity` preia tot ce are deja o activitate Android. Știe să apară pe ecran și să încarce un layout, fără să scriem noi acest cod. |
| `@Override` | **suprascriere**: scriem varianta noastră a unei metode moștenite. Dacă greșim numele metodei, compilatorul ne anunță. |
| `super.onCreate(...)` | apelează varianta din clasa de bază, ca Android să-și facă partea, apoi rulează codul nostru. |

La Laboratorul 2 am suprascris `onStart()`, `onResume()`, `onPause()` și celelalte metode de lifecycle. La Laboratorul 3, `BoardView extends View` și suprascrie `onDraw()`, ca să deseneze tabla, și `onTouchEvent()`, ca să afle unde atingem.

## 6. „Este un” și „are un”

*Slide-ul 11.* Două relații între clase:

- **„Este un”**: `BoardView` **este un** `View`. Folosim `extends`. Așa îl putem pune în layout și desena.
- **„Are un”**: `BoardView` **are un** `GameState`, păstrat într-un câmp. Relația aceasta se numește **compunere**.

```java
public class BoardView extends View {
    private final GameState state = new GameState();
}
```

În Snake, fiecare clasă are rolul ei: `GameState` are regulile, `BoardView` desenează, `GameLoop` repetă pașii, iar `GameActivity` le leagă. `GameActivity` are un `BoardView` și un `GameLoop`.

## 7. final, static și pachete

*Slide-ul 12.*

```java
package ro.so.android.popescuandrei;

import android.util.Log;

public class BoardView extends View {
    private static final String TAG = "Lab04";
    public static final int COLS = 10;
    public static final int ROWS = 10;
}
```

| Cuvânt | Ce înseamnă | Exemplu |
|---|---|---|
| `final` | valoarea nu se mai schimbă după ce a fost dată | `col` și `row` din `Cell`: o celulă nu se mută; când șarpele înaintează, creăm o celulă nouă |
| `static` | aparține clasei, nu fiecărui obiect | `COLS`: toate tablele au 10 coloane |
| `static final` | o **constantă**; se scrie cu litere mari | `TAG`, `COLS`, `ROWS` |
| `package` | pachetul în care stă clasa | de aceea ați schimbat prima linie din fișierele starterului |
| `import` | aduce o clasă din alt pachet | `Log` din `android.util` |

## 8. Tipuri și operatori

*Slide-ul 13.*

| Tip | Pentru ce | Exemplu din laborator |
|---|---|---|
| `int` | numere întregi | coloane, scor |
| `long` | numere întregi mari | intervalul `300L`, momentul `System.currentTimeMillis()` |
| `float` | numere cu zecimale | pixeli |
| `boolean` | `true` sau `false` | `directionChanged` |
| `String` | text | `TAG` |

**Cast:** `(int)` transformă un număr cu zecimale în întreg, tăind zecimalele. La Laboratorul 3, `(int) (x / cellSize)` a transformat poziția atingerii, în pixeli, în număr de coloană.

**Modulo `%`** întoarce restul împărțirii: `17 % 5` este 2. La Laboratorul 4 l-am folosit ca șarpele să treacă prin margine:

| Situația | Calculul | Rezultat |
|---|---|---|
| în coloana 9, merge spre dreapta | `(9 + 1 + 10) % 10` | 0: reapare în stânga |
| în coloana 0, merge spre stânga | `(0 - 1 + 10) % 10` | 9: reapare în dreapta |

Adunăm `+ 10` ca să nu ajungem la un număr negativ.

**Operatori logici:**

| Operator | Înseamnă |
|---|---|
| `&&` | și: ambele condiții sunt adevărate |
| `\|\|` | sau: măcar una este adevărată |
| `!` | nu: neagă condiția |

## 9. if, for și switch

*Slide-ul 14.*

```java
if (running) {
    return;
}
```

**`if` cu `return` la început** este un tipar folosit des: dacă o condiție nu e îndeplinită, ieșim imediat din metodă. În `GameLoop`, `start()` iese dacă bucla rulează deja, ca să nu pornim două bucle.

```java
for (int i = 0; i < size; i++) { }

for (Cell cell : state.snake) {
    drawCell(canvas, cell, paint);
}
```

- **`for` clasic**: când avem nevoie de poziție (`i`).
- **`for-each`**: trece prin fiecare element al unei liste, fără poziție. Îl folosim la desenarea șarpelui și a obstacolelor.

```java
switch (event.getActionMasked()) {
    case MotionEvent.ACTION_DOWN:
        return true;
    default:
        return super.onTouchEvent(event);
}
```

**`switch`** alege ce cod rulează după o valoare. În `onTouchEvent()` alegem după tipul atingerii. Aici fiecare `case` se termină cu `return`. Când nu folosiți `return`, puneți `break;` la finalul fiecărui `case`; altfel se execută și codul de la `case`-ul următor.

## 10. Liste: ArrayList

*Slide-ul 15.*

```java
List<Cell> snake = new ArrayList<>();
snake.add(0, new Cell(5, 4));        // cap nou, in fata
snake.remove(snake.size() - 1);      // scoatem coada
Cell head = snake.get(0);            // capul
```

`ArrayList` este o listă care își schimbă singură dimensiunea. `<Cell>` spune ce conține: doar obiecte `Cell`. Asta se numește **generic**.

| Metodă | Ce face |
|---|---|
| `add(x)` | adaugă la final |
| `add(0, x)` | adaugă pe poziția 0, în față |
| `get(i)` | citește elementul de pe poziția `i` |
| `remove(i)` | scoate elementul de pe poziția `i` |
| `size()` | câte elemente sunt |

**Numărarea începe de la 0.** Capul este `get(0)`, iar coada este `get(size() - 1)`. Așa funcționează mișcarea de la Laboratorul 4: `add(0, ...)` pune un cap nou în față, iar `remove(size() - 1)` scoate coada.

**`null`** înseamnă că nu avem niciun obiect. Dacă apelăm o metodă pe `null`, aplicația se oprește cu `NullPointerException`. De aceea, la Laboratorul 3, am verificat `if (cell != null)` după `cellFromTouch()`, care întoarce `null` pentru o atingere în afara tablei.

## 11. Cod transmis ca parametru

*Slide-ul 16.* Uneori unei metode nu-i dăm o valoare, ci o bucată de cod. Butonul trebuie să știe ce să facă la click, așa că îi dăm un obiect cu metoda `onClick()`.

```java
// Clasa anonima: o clasa fara nume, scrisa pe loc.
buttonUp.setOnClickListener(new View.OnClickListener() {
    @Override
    public void onClick(View v) {
        boardView.changeDirection(0, -1);
    }
});

// Lambda: aceeasi idee, scrisa scurt.
buttonUp.setOnClickListener(v -> boardView.changeDirection(0, -1));
```

`v -> ...` înseamnă „primești `v` și rulezi codul de după săgeată”. Cele două variante fac exact același lucru.

În `GameLoop`, `tick` este un `Runnable`: un obiect care are o singură metodă, `run()`. `Handler` îl primește și îl rulează mai târziu.

## 12. Ce apare nou la Laboratorul 5

*Slide-ul 17.*

```java
enum Status {
    RUNNING, GAME_OVER, WON
}
```

**`enum`** definește o listă fixă de valori. Starea partidei poate fi doar `RUNNING`, `GAME_OVER` sau `WON`, nimic altceva.

```java
int limit = eating ? snake.size() : snake.size() - 1;
```

**`? :`** este un `if` cu `else` scris pe un rând: dacă `eating` este adevărat, rezultatul este `snake.size()`, altfel `snake.size() - 1`.

```java
Random random = new Random();
int col = random.nextInt(10);   // un numar de la 0 la 9
```

**`Random`** generează numere la întâmplare. `nextInt(10)` dă un număr de la 0 la 9. Îl folosim ca să alegem celula hranei.

## 13. Ce apare nou la Laboratoarele 6 și 7

Aceste elemente nu sunt în prezentare, dar apar în codul din laboratoare.

### Interfață: `interface`

```java
@Dao
public interface GameResultDao {
    long insert(GameResult result);
    List<GameResult> getAll();
}
```

O **interfață** spune ce metode există, fără să le scrie corpul. Altă clasă le scrie. La `GameResultDao`, corpul metodelor îl scrie Room, la compilare. Și `View.OnClickListener` de la secțiunea 11 este o interfață: are o singură metodă, `onClick()`.

### Adnotări: `@...`

`@Override`, `@NonNull`, `@Entity`, `@PrimaryKey`, `@Dao`, `@Insert`, `@Query` sunt **adnotări**: etichete puse pe clase, câmpuri sau metode. Nu schimbă singure codul, dar sunt citite de compilator sau de biblioteci. Room citește `@Entity` și creează tabela, citește `@Query` și verifică SQL-ul.

### Clasă abstractă: `abstract`

```java
public abstract class GameDatabase extends RoomDatabase {
    public abstract GameResultDao gameResultDao();
}
```

O clasă **abstractă** nu poate fi creată direct cu `new`. Metoda `gameResultDao()` nu are corp. Room creează la compilare o subclasă, `GameDatabase_Impl`, care scrie corpul. De aceea, fără `annotationProcessor` în Gradle, aplicația se oprește cu eroarea `GameDatabase_Impl does not exist`.

### O singură instanță: `static` și `getInstance()`

```java
private static volatile GameDatabase instance;

public static GameDatabase getInstance(Context context) {
    if (instance == null) {
        synchronized (GameDatabase.class) {
            if (instance == null) {
                instance = Room.databaseBuilder(...).build();
            }
        }
    }
    return instance;
}
```

Câmpul `instance` este `static`, deci există o singură dată pentru toată aplicația. `getInstance()` creează baza doar la primul apel și apoi o întoarce pe aceeași. `synchronized` și `volatile` împiedică două fire să creeze baza în același timp.

### Clasă în interiorul altei clase

```java
public class GameResultAdapter extends RecyclerView.Adapter<GameResultAdapter.ViewHolder> {

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView date;
        ...
    }
}
```

`ViewHolder` este scrisă în interiorul lui `GameResultAdapter`, pentru că este folosită doar de el. Din afară se scrie `GameResultAdapter.ViewHolder`. `<GameResultAdapter.ViewHolder>` este din nou un generic: spune cu ce fel de rânduri lucrează Adapterul.

### Excepții: `try` și `catch`

```java
try {
    long rowId = dao.insert(result);
    runOnUiThread(() -> onSaveSuccess(result, rowId));
} catch (Exception e) {
    Log.e(TAG, "SALVARE esuata: " + result.roundId, e);
    runOnUiThread(() -> onSaveError(result));
}
```

O **excepție** este o eroare apărută în timpul rulării. Codul din `try` rulează normal. Dacă apare o excepție, Java sare în `catch`, în loc să oprească aplicația. Acolo tratăm eroarea: o scriem în Logcat și arătăm un mesaj.

### Fire de execuție și lambda

```java
GameDatabase.IO.execute(() -> {
    // ruleaza pe firul de lucru
});
```

`() -> { ... }` este o lambda fără parametri: un `Runnable`, ca `tick` de la secțiunea 11. `execute` îl rulează pe alt fir, nu pe firul principal. `runOnUiThread(...)` primește tot un `Runnable` și îl rulează pe firul principal.

Lambda rulează **mai târziu**. Dacă ar citi direct câmpul `pendingResult`, ar putea găsi altă valoare, de exemplu după un Restart. De aceea copiem întâi valoarea într-o variabilă locală, `GameResult result = pendingResult;`, iar lambda folosește copia.

### `equals()` și `==`

```java
GameState.Status.WON.name().equals(item.outcome)   // acelasi text?
result != pendingResult                            // alt obiect?
```

- Pentru **text** folosiți `equals()`: compară literele.
- `==` și `!=` la obiecte verifică dacă este **același obiect**, nu dacă au același conținut. În `onSaveSuccess()` asta vrem: aflăm dacă rezultatul primit este chiar obiectul rundei curente.

`Status.WON.name()` dă textul `"WON"`. Așa salvăm valoarea unui `enum` în baza de date, ca `String`.

### Alte clase noi

| Clasă sau metodă | Ce face |
|---|---|
| `UUID.randomUUID().toString()` | un text unic, folosit ca ID al rundei |
| `System.currentTimeMillis()` | momentul de acum, în milisecunde de la 1 ianuarie 1970, ca `long` |
| `new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())` | transformă momentul într-un text de forma `19.11.2026 13:50` |

## 14. Exerciții

Le puteți rula într-un proiect Java simplu, în IntelliJ IDEA sau online, sau într-o metodă de test din Android Studio. Soluțiile sunt sub fiecare exercițiu.

**1.** Scrieți metoda `static int suma(int n)`, care întoarce 1 + 2 + … + n. `suma(4)` trebuie să dea 10.

<details>
<summary>Soluție</summary>

```java
static int suma(int n) {
    int rezultat = 0;
    for (int i = 1; i <= n; i++) {
        rezultat = rezultat + i;
    }
    return rezultat;
}
```

`rezultat` pornește de la 0, pentru că adunarea cu 0 nu schimbă nimic. La factorial porneam de la 1.

</details>

**2.** Scrieți clasa `Contor`, cu un câmp `private int valoare` și metodele `creste()` și `getValoare()`. Creați două obiecte și arătați că fiecare are valoarea lui.

<details>
<summary>Soluție</summary>

```java
public class Contor {
    private int valoare = 0;

    public void creste() {
        valoare++;
    }

    public int getValoare() {
        return valoare;
    }
}
```

```java
Contor a = new Contor();
Contor b = new Contor();
a.creste();
a.creste();
b.creste();
System.out.println(a.getValoare());   // 2
System.out.println(b.getValoare());   // 1
```

</details>

**3.** Șarpele este în rândul 0 și merge în sus (`dy = -1`). Tabla are 10 rânduri. Ce rând nou dă `(0 + (-1) + 10) % 10`?

<details>
<summary>Soluție</summary>

`(0 - 1 + 10) % 10 = 9 % 10 = 9`. Șarpele reapare în rândul 9, jos.

</details>

**4.** Rescrieți lambda de mai jos ca clasă anonimă.

```java
buttonDown.setOnClickListener(v -> boardView.changeDirection(0, 1));
```

<details>
<summary>Soluție</summary>

```java
buttonDown.setOnClickListener(new View.OnClickListener() {
    @Override
    public void onClick(View v) {
        boardView.changeDirection(0, 1);
    }
});
```

</details>

**5.** Ce se întâmplă la rularea codului de mai jos și cum îl reparați?

```java
Cell cell = null;
Log.d(TAG, "col=" + cell.col);
```

<details>
<summary>Soluție</summary>

Aplicația se oprește cu `NullPointerException`, pentru că citim `col` de la un obiect care nu există. Reparăm verificând întâi:

```java
if (cell != null) {
    Log.d(TAG, "col=" + cell.col);
}
```

</details>

**6.** Scrieți un `enum Directie` cu valorile `SUS`, `JOS`, `STANGA`, `DREAPTA` și o metodă `static int dx(Directie d)`, care întoarce -1 pentru `STANGA`, 1 pentru `DREAPTA` și 0 în rest. Folosiți `switch`.

<details>
<summary>Soluție</summary>

```java
enum Directie {
    SUS, JOS, STANGA, DREAPTA
}

static int dx(Directie d) {
    switch (d) {
        case STANGA:
            return -1;
        case DREAPTA:
            return 1;
        default:
            return 0;
    }
}
```

</details>
