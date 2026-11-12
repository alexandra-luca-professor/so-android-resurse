# Laborator 6 — Record și setări persistente

Lucrați în același proiect din Laboratoarele 1–5. Codul de mai jos se adaugă peste **Laboratorul 5 rezolvat**: jocul trebuie să aibă hrană, scor, final și dialogul cu Restart și Meniu.

**Ce obțineți:** cel mai bun scor (recordul) apare în meniu și în dialogul de final, iar viteza aleasă (Lent sau Rapid) rămâne aleasă. Ambele se păstrează și după ce aplicația este oprită și pornită din nou.

**Pe scurt:** actualizați `so-android-resurse`, copiați cele două fișiere noi, faceți modificările din pașii 1–8, verificați în Logcat și cu Stop + Run, apoi faceți commit-urile, tag-ul `lab-06` și push.

## Ce trebuie să știți

- **Memorie și persistență:** variabilele trăiesc doar cât trăiește procesul aplicației. Ce scriem pe disc rămâne și după ce procesul este oprit.
- **SharedPreferences:** valori simple salvate într-un fișier, sub formă de cheie → valoare. La noi: `best_score` (recordul) și `interval_ms` (viteza).
- **`apply()`:** salvează valoarea fără să blocheze jocul. Fără `apply()`, valoarea nu se salvează.
- **`contains()`:** spune dacă recordul a fost salvat vreodată. Așa afișăm „Fără record încă” în loc de un record fals de 0.
- **Recordul** se compară doar la finalul rundei și se salvează doar dacă scorul este mai bun.
- **Setarea** (viteza) trebuie să facă trei lucruri: să se salveze, să se aplice în joc și să se vadă pe buton.
- **Verificarea corectă** se face oprind procesul (Stop) și pornind din nou (Run). Home nu oprește procesul, deci nu dovedește nimic.

## Cum luați fișierele

Din terminalul proiectului:

```
cd ../so-android-resurse
git pull
```

Fișierele pentru acest laborator sunt în:

```
so-android-resurse/laboratoare/lab06/starter
```

După `git pull`, închideți terminalul și deschideți unul nou, ca să lucrați din nou în proiectul vostru.

## Fișiere noi

| Fișier | Unde îl puneți |
|---|---|
| `java/GamePrefs.java` | pachetul vostru, în `kotlin+java` |
| `res/values/strings_lab06.xml` | `app/src/main/res/values/`, lângă `strings.xml` |

În `GamePrefs.java` schimbați prima linie cu pachetul vostru.

`GamePrefs` face toate citirile și scrierile în SharedPreferences: recordul (cheia `best_score`) și viteza (cheia `interval_ms`). Restul laboratorului înseamnă modificări în fișierele voastre: `GameActivity`, `MainActivity`, `activity_main.xml` și `dialog_game_over.xml`. Pașii de mai jos arată exact ce adăugați și unde.

## Pasul 1. Tag-ul

În toate clasele care au `TAG`, schimbați în:

```java
private static final String TAG = "Lab06";
```

## Pasul 2. Layout-urile

În `activity_main.xml`, sub textul de descriere, adăugați locul în care apare recordul:

```xml
<!-- Aici scriem "Record: X" sau "Fara record inca". -->
<TextView
    android:id="@+id/textBest"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginTop="16dp"
    android:gravity="center"
    android:textSize="20sp"
    android:textStyle="bold" />
```

În `dialog_game_over.xml`, sub textul „puncte”:

```xml
<!-- Aici scriem "Record: X" sau "Record nou: X". -->
<TextView
    android:id="@+id/dialogBest"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:layout_marginTop="12dp"
    android:textSize="16sp"
    android:textStyle="bold" />
```

## Pasul 3. `GameActivity.java` — câmpurile

Lângă celelalte câmpuri adăugați:

```java
private GamePrefs prefs;
private boolean hasBest;   // avem deja un record?
private int bestScore;     // recordul, citit o singura data
private Button buttonSlow;
private Button buttonFast;
```

## Pasul 4. `GameActivity.java` — citirea la pornire

În `onCreate()`, după `new GameLoop(...)`, înlocuiți liniile vechi pentru Lent și Rapid (de la Laboratorul 4) și linia `gameLoop.setIntervalMs(300L);` cu:

```java
prefs = new GamePrefs(this);

// Citim recordul o singura data, la pornire.
hasBest = prefs.hasBestScore();
bestScore = prefs.getBestScore();

// Aplicam viteza salvata inainte ca bucla sa porneasca in onResume().
int intervalMs = prefs.getIntervalMs();
gameLoop.setIntervalMs(intervalMs);

buttonSlow = findViewById(R.id.buttonSlow);
buttonFast = findViewById(R.id.buttonFast);

buttonSlow.setOnClickListener(v -> selectSpeed(GamePrefs.INTERVAL_SLOW_MS));
buttonFast.setOnClickListener(v -> selectSpeed(GamePrefs.INTERVAL_FAST_MS));

// Butonul ales apare evidentiat de la inceput.
updateSpeedButtons(intervalMs);
```

## Pasul 5. `GameActivity.java` — recordul la final

În acțiunea primită de `GameLoop`, în blocul `if (boardView.isGameOver())`, înlocuiți linia `showGameOverDialog();` cu:

```java
// Comparam scorul cu recordul, apoi afisam dialogul.
boolean newBest = updateBestScore(boardView.getScore());
showGameOverDialog(newBest);
```

Adăugați metoda:

```java
// Salvam recordul doar daca nu avem inca unul sau daca scorul e mai bun.
private boolean updateBestScore(int candidate) {
    if (!hasBest || candidate > bestScore) {
        prefs.saveBestScore(candidate);
        hasBest = true;
        bestScore = candidate;
        Log.d(TAG, "RECORD NOU: " + candidate);
        return true;
    }

    return false;
}
```

## Pasul 6. `GameActivity.java` — viteza

Adăugați metodele:

```java
// Setarea face trei lucruri: se salveaza, se aplica in joc si se vede pe buton.
private void selectSpeed(int intervalMs) {
    prefs.saveIntervalMs(intervalMs);
    gameLoop.setIntervalMs(intervalMs);
    updateSpeedButtons(intervalMs);
    Log.d(TAG, "SETARE salvata: interval=" + intervalMs + " ms");
}

// Butonul ales este plin, celalalt semitransparent. Ambele raman active.
private void updateSpeedButtons(int intervalMs) {
    buttonSlow.setAlpha(intervalMs == GamePrefs.INTERVAL_SLOW_MS ? 1f : 0.5f);
    buttonFast.setAlpha(intervalMs == GamePrefs.INTERVAL_FAST_MS ? 1f : 0.5f);
}
```

## Pasul 7. `GameActivity.java` — recordul în dialog

Metoda `showGameOverDialog()` primește acum un parametru:

```java
private void showGameOverDialog(boolean newBest) {
```

În ea, după linia `dialogScore.setText(...)`, adăugați:

```java
// "Record nou: X" daca recordul a fost batut, altfel "Record: X".
TextView dialogBest = content.findViewById(R.id.dialogBest);
dialogBest.setText(getString(
        newBest ? R.string.new_best_score : R.string.best_score,
        bestScore
));
```

## Pasul 8. `MainActivity.java` — recordul în meniu

Import nou:

```java
import android.widget.TextView;
```

Câmpuri noi:

```java
private GamePrefs prefs;
private TextView textBest;
```

În `onCreate()`, după linia cu PID-ul:

```java
prefs = new GamePrefs(this);
textBest = findViewById(R.id.textBest);
```

La finalul lui `onResume()`:

```java
// Citim recordul aici, ca sa apara si cand ne intoarcem din joc.
showBestScore();
```

Adăugați metoda:

```java
// "Record: X" daca avem un record, altfel "Fara record inca".
private void showBestScore() {
    if (prefs.hasBestScore()) {
        textBest.setText(getString(R.string.best_score, prefs.getBestScore()));
    } else {
        textBest.setText(R.string.no_best_score);
    }
}
```

## Verificare

Deschideți Logcat (bara din stânga jos) și scrieți în filtru `tag:Lab06`. În blocurile de mai jos, `...` înseamnă alte linii, iar numerele (PID, scor, TICK) diferă la voi.

### 1. Prima pornire

Ca să porniți de la zero, ștergeți datele aplicației din terminal (puneți pachetul vostru):

```
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell pm clear ro.so.android.numeprenume
```

Dacă terminalul spune că nu recunoaște comanda, verificați că ați copiat și `&` de la început.

Porniți aplicația cu **Run**. Meniul arată **„Fără record încă”**, iar în Logcat apare:

```
MainActivity onCreate
MainActivity PID=12345
...
MainActivity onResume
```

Notați numărul de după `PID=`. Vă trebuie la pasul 5.

### 2. Primul record

Apăsați Start joc. Butonul **Lent** este cel plin (viteza implicită). Jucați o rundă. La final, dialogul arată **„Record nou: X”**, iar în Logcat:

```
VITEZA: interval=300 ms
...
START
TICK 1, interval=300 ms
...
STOP
FINAL: GAME_OVER, scor=2
RECORD NOU: 2
```

Apăsați Meniu: sub titlu apare **„Record: 2”**.

### 3. Viteza Rapid

Apăsați Start joc și **imediat** Rapid. Șarpele pornește spre perete, iar după ce apare dialogul de final butoanele nu se mai pot apăsa. Butonul Rapid devine plin, Lent semitransparent, iar în Logcat:

```
VITEZA: interval=150 ms
SETARE salvata: interval=150 ms
TICK 7, interval=150 ms
```

### 4. O rundă mai slabă

Jucați o rundă cu scor mai mic. Dialogul arată **„Record: 2”**, cu același număr. În Logcat apare `FINAL: GAME_OVER, scor=0`, dar **nu** apare `RECORD NOU`.

### 5. Oprire și pornire din nou

1. Opriți aplicația cu **Stop** (pătratul roșu din bara de sus a Android Studio).
2. Porniți-o din nou cu **Run** (triunghiul verde).
3. Meniul arată tot **„Record: 2”**.
4. În Logcat, linia `MainActivity PID=...` are **alt număr** decât la pasul 1: procesul este nou, deci memoria s-a golit și valorile au fost citite din fișier.
5. Apăsați Start joc: **Rapid** este butonul plin, iar în Logcat apare `TICK ..., interval=150 ms`.

Nu folosiți Home pentru această verificare: procesul poate rămâne pornit. Nu folosiți nici „Șterge datele”: ar șterge chiar valorile pe care le verificăm.

### 6. Fișierul cu valorile salvate

1. În Android Studio deschideți **Device Explorer**: iconița cu telefon și lupă din bara din dreapta, sau View → Tool Windows → Device Explorer.
2. Mergeți la `data/data/ro.so.android.numeprenume/shared_prefs/`, cu pachetul vostru. Pe unele versiuni calea începe cu `data/user/0/` în loc de `data/data/`.
3. Dați dublu-click pe `snake.xml`. Veți vedea ceva de genul:

    ```xml
    <map>
        <int name="best_score" value="2" />
        <int name="interval_ms" value="150" />
    </map>
    ```

Cheile sunt cele din `GamePrefs`. Ce se deschide este o copie pe calculator: după ce mai jucați, închideți fișierul și deschideți-l din nou ca să vedeți valorile noi.

## Probleme frecvente

| Ce vedeți | Ce verificați |
|---|---|
| Roșu la `R.id.textBest` sau `R.id.dialogBest` | TextView-urile din pasul 2 lipsesc sau au alt `id`. |
| Roșu la `R.string.best_score` | `strings_lab06.xml` nu este în `res/values`. |
| Roșu la `GamePrefs` | Prima linie din `GamePrefs.java` nu are pachetul vostru. |
| Meniul arată mereu „Fără record încă” | `updateBestScore()` nu este apelată la final sau lipsește `showBestScore()` din `onResume()`. |
| Recordul se schimbă și la o rundă mai slabă | Lipsește condiția `if (!hasBest \|\| candidate > bestScore)`. |
| Butonul arată Rapid, dar șarpele merge lent | Lipsește `gameLoop.setIntervalMs(...)` din `selectSpeed()` sau din `onCreate()`. |
| După Stop + Run viteza revine la Lent | Lipsește `prefs.saveIntervalMs(...)` din `selectSpeed()`. |
| Nu apare nimic în Logcat | Filtrul nu este `tag:Lab06` sau nu ați schimbat `TAG` la pasul 1. |
| `adb` nu este recunoscut | Copiați comanda întreagă, cu `&` și calea completă. |

## Pentru proiect

În jocul vostru faceți același lucru, cu recordul și setarea din documentul cu cerințe:

- **mai mult = mai bine** (puncte, retururi): păstrați `candidate > bestScore`;
- **mai puțin = mai bine** (timp, mutări): folosiți `candidate < bestScore`. Aici `hasBest` este obligatoriu: cu recordul implicit 0, primul rezultat nu s-ar salva niciodată;
- apelați `updateBestScore()` doar când runda s-a terminat cum cere jocul vostru (de exemplu, la Labirint, doar la ieșire);
- setarea trebuie să se salveze, să se aplice în joc și să se vadă pe ecran.

## Predare

În README-ul proiectului vostru scrieți pe scurt ce fișiere ați adăugat sau modificat și ce ați verificat: `RECORD NOU`, `SETARE salvata`, PID-ul diferit după Stop + Run și valorile din `snake.xml`.

Faceți câte un commit după fiecare etapă. Fiecare commit trebuie să conțină o aplicație care pornește.

| Etapa | Mesajul commit-ului |
|---|---|
| Fișierele noi, tag-ul și layout-urile (pașii 1, 2) | `Lab 6: GamePrefs si layout` |
| Recordul și viteza în ecranul jocului (pașii 3–7) | `Lab 6: record si viteza in joc` |
| Recordul în meniu și README-ul (pasul 8) | `Lab 6: record in meniu` |

După fiecare etapă:

```
git status
git add .
git commit -m "Lab 6: record si viteza in joc"
git push
```

La final puneți tag-ul și trimiteți-l pe GitHub:

```
git tag lab-06
git push origin lab-06
```

Pe GitHub verificați că la **Commits** apar toate commit-urile, iar la **Tags** apare `lab-06`. Dacă tag-ul nu apare pe GitHub, nu aveți predarea făcută.
