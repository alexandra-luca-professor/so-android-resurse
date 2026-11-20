# Laborator 7 — Istoricul partidelor

Lucrați în același proiect din Laboratoarele 1–6. Codul de mai jos se adaugă peste **Laboratorul 6 rezolvat**: jocul are final cu dialogul Restart/Meniu, record și viteză salvate.

**Ce obțineți:** fiecare partidă terminată se salvează într-o bază de date, cu scorul, felul în care s-a terminat și data. Din meniu deschideți un ecran nou, **Istoric**, cu toate partidele, cele mai noi primele. Istoricul rămâne și după ce aplicația este oprită și pornită din nou.

**Pe scurt:** actualizați `so-android-resurse`, adăugați Room în Gradle, copiați fișierele noi, faceți modificările din pașii 1–6, verificați în emulator, în Logcat și în Database Inspector, apoi faceți commit-urile, tag-ul `lab-07` și push.

Dacă nu ați mai lucrat cu SQL sau vreți să vă reamintiți, citiți întâi [Recapitularea SQL](../Recapitulare_SQL.md). Toate exemplele de acolo folosesc tabela din acest laborator.

## Ce trebuie să știți

| Cuvânt | Ce înseamnă |
|---|---|
| bază de date | Un loc în care datele stau organizate în tabele și rămân salvate după oprirea aplicației. |
| tabelă, rând, coloană | Tabela `game_results` are câte un **rând** pentru fiecare partidă. **Coloanele** sunt informațiile despre partidă: `roundId`, `resultValue`, `metric`, `outcome`, `finishedAt`. |
| cheie primară | Coloana care identifică unic fiecare rând. La noi, `roundId`. |
| SQL | Limbajul cu care lucrăm cu baza de date: `INSERT` adaugă, `SELECT` citește. |
| SQLite | Baza de date inclusă în Android. Datele stau într-un singur fișier, `snake_history.db`. |
| Room | Biblioteca prin care folosim SQLite. Noi scriem clase și adnotări (`@Entity`, `@Dao`), iar Room scrie restul codului. |
| Entity | Clasa care descrie tabela: `GameResult`. Fiecare câmp devine o coloană. |
| DAO | *Data Access Object*: interfața cu operațiile pe tabelă, `GameResultDao`. Tot SQL-ul stă aici. |
| Database | Clasa care creează baza de date și ne dă DAO-ul: `GameDatabase`. |
| fir principal | Firul care desenează ecranul și răspunde la butoane. Dacă îl ținem ocupat, aplicația îngheață. |
| fir de lucru | Un fir separat pentru operații care pot dura, cum este baza de date. Room nu ne lasă să o folosim de pe firul principal. |
| `runOnUiThread()` | Ne întoarce pe firul principal, pentru că doar de acolo avem voie să modificăm ecranul. |
| RecyclerView | Lista de pe ecranul Istoric. Poate avea oricâte rânduri și refolosește rândurile care ies din ecran. |
| Adapter | Pune datele în rândurile listei: `GameResultAdapter`. |

Recordul și viteza de la Laboratorul 6 rămân în SharedPreferences, unde se potrivesc: sunt valori simple. Istoricul este o listă care crește cu fiecare partidă, deci îl punem într-o bază de date.

## Cum funcționează, pe scurt

Sunt două drumuri separate: unul scrie în bază, celălalt citește.

```
1. Runda se termină   →  GameActivity: captureResult(), apoi saveResult()
                       →  pe firul de lucru: dao.insert(...)
                       →  pe firul principal: onSaveSuccess()  →  în dialog apare „Salvat în istoric”

2. Apăsați Istoric    →  HistoryActivity: loadHistory()
                       →  pe firul de lucru: dao.getAll()
                       →  pe firul principal: showResults()  →  adapter.setItems(...)  →  lista apare pe ecran
```

Fiecare rundă primește la început un `roundId` nou. Așa, două runde cu același scor apar ca două rânduri separate.

## Cum luați fișierele

Din terminalul proiectului:

```
cd ../so-android-resurse
git pull
```

Fișierele pentru acest laborator sunt în:

```
so-android-resurse/laboratoare/lab07/starter
```

După `git pull`, închideți terminalul și deschideți unul nou, ca să lucrați din nou în proiectul vostru.

## Fișiere noi

| Fișier | Unde îl puneți | Ce face |
|---|---|---|
| `java/GameResult.java` | pachetul vostru, în `kotlin+java` | tabela `game_results` (Entity) |
| `java/GameResultDao.java` | pachetul vostru, în `kotlin+java` | inserarea și citirea partidelor (DAO) |
| `java/GameDatabase.java` | pachetul vostru, în `kotlin+java` | baza de date și firul de lucru `IO` |
| `java/GameResultAdapter.java` | pachetul vostru, în `kotlin+java` | rândurile din listă |
| `java/HistoryActivity.java` | pachetul vostru, în `kotlin+java` | ecranul Istoric |
| `res/layout/activity_history.xml` | `app/src/main/res/layout/` | layout-ul ecranului Istoric |
| `res/layout/item_game_result.xml` | `app/src/main/res/layout/` | layout-ul unui rând din listă |
| `res/values/strings_lab07.xml` | `app/src/main/res/values/`, lângă `strings.xml` | textele noi |

Fișierele sunt complete. Citiți comentariile din ele: explică fiecare parte.

Layout-urile folosesc culorile `snake_accent` și `snake_text_muted` de la Laboratorul 5 (`colors_lab05.xml`) și textul `back_to_menu` din `strings.xml`. Dacă la voi au alte nume, schimbați-le în cele două layout-uri.

## Pasul 1. Room și RecyclerView în Gradle

Room și RecyclerView sunt biblioteci. Le scriem în Gradle, iar Android Studio le descarcă la Sync. **Pentru acest pas aveți nevoie de internet.**

În Android Studio, în panoul din stânga (vederea **Android**), deschideți **Gradle Scripts**.

**1.** În `libs.versions.toml`, la secțiunea `[versions]`, adăugați:

```toml
room = "2.8.5"
recyclerview = "1.4.0"
```

La secțiunea `[libraries]`, adăugați:

```toml
room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
recyclerview = { group = "androidx.recyclerview", name = "recyclerview", version.ref = "recyclerview" }
```

**2.** În `build.gradle.kts (Module :app)`, în blocul `dependencies { ... }`, adăugați:

```kotlin
implementation(libs.recyclerview)
implementation(libs.room.runtime)
annotationProcessor(libs.room.compiler)
```

**3.** Sus apare bara galbenă **Sync Now**. Apăsați-o (sau iconița cu elefant din bara de sus) și așteptați să se termine.

`room-runtime` este biblioteca folosită de aplicație. `room-compiler` rulează la compilare și scrie codul pentru `GameResultDao` și `GameDatabase`. De aceea are `annotationProcessor`, nu `implementation`. Dacă puneți `implementation`, proiectul se compilează, dar aplicația se închide cu eroarea `GameDatabase_Impl does not exist`.

## Pasul 2. Fișierele noi și tag-ul

**1.** Copiați fișierele conform tabelului de mai sus. Pentru fișierele Java, dați Paste direct pe pachetul vostru în Android Studio. Pentru layout-uri, Paste pe `res/layout`. Pentru `strings_lab07.xml`, Paste pe `res/values`.

**2.** În cele cinci fișiere Java schimbați prima linie cu pachetul vostru:

```java
package ro.so.android.numeprenume;
```

**3.** În toate clasele care au `TAG`, schimbați în:

```java
private static final String TAG = "Lab07";
```

`HistoryActivity` are deja `"Lab07"`.

## Pasul 3. Ecranul nou în `AndroidManifest.xml`

Fiecare ecran nou trebuie declarat în manifest, ca la Laboratorul 2. Sub declarația lui `InstructionsActivity`, adăugați:

```xml
<activity
    android:name=".HistoryActivity"
    android:exported="false" />
```

**Rulați.** Aplicația pornește la fel ca la Laboratorul 6. Încă nu se vede nimic nou. Faceți primul commit (vezi [Predare](#predare)).

## Pasul 4. Butonul Istoric din meniu

În `activity_main.xml`, sub butonul `buttonInstructions`, adăugați:

```xml
<Button
    android:id="@+id/buttonHistory"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginTop="16dp"
    android:text="@string/open_history" />
```

În `MainActivity.java`, în `onCreate()`, sub codul butonului Instrucțiuni, adăugați:

```java
Button buttonHistory = findViewById(R.id.buttonHistory);

buttonHistory.setOnClickListener(view -> {
    Log.d(TAG, "Deschidem HistoryActivity");

    Intent intent = new Intent(
            MainActivity.this,
            HistoryActivity.class
    );

    startActivity(intent);
});
```

Este același cod ca la butonul Instrucțiuni, cu alt buton și alt ecran.

**Rulați.** Apăsați **Istoric**. Apare „Istoricul partidelor” și mesajul „Nu ai partide terminate.”, pentru că încă nu salvăm nimic. Faceți al doilea commit.

## Pasul 5. Starea salvării în dialogul de final

În `dialog_game_over.xml`, sub TextView-ul `dialogBest` (cel adăugat la Laboratorul 6), adăugați:

```xml
<!-- Starea salvarii in istoric: se salveaza, salvat sau eroare. -->
<TextView
    android:id="@+id/dialogSaveStatus"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:layout_marginTop="8dp"
    android:textColor="@color/snake_text_muted"
    android:textSize="13sp" />

<!-- Apare doar daca salvarea a esuat. -->
<Button
    android:id="@+id/dialogButtonRetrySave"
    style="@style/Widget.Material3.Button.TextButton"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/save_retry"
    android:visibility="gone" />
```

## Pasul 6. `GameActivity.java`: salvarea rundei

Aici este partea cea mai importantă a laboratorului: **când** salvăm runda și **cum** știm că s-a salvat.

### 6a. Import nou

Sub `import com.google.android.material.dialog.MaterialAlertDialogBuilder;`, adăugați:

```java
import java.util.UUID;
```

`UUID` generează texte unice, de forma `e87d3e35-ffb2-4b8e-b735-ee27451d0650`. Le folosim ca ID pentru runde.

### 6b. Câmpurile noi

Lângă celelalte câmpuri (sub `buttonFast`), adăugați:

```java
private GameResultDao dao;
private String roundId;            // ID-ul rundei curente
private GameResult pendingResult;  // rezultatul capturat la final, pastrat pentru reincercare
private boolean saveScheduled;     // salvarea a fost trimisa pe firul de lucru
private boolean saveConfirmed;     // baza a confirmat salvarea
private TextView dialogSaveStatus;
private Button dialogButtonRetrySave;
```

Cele două `boolean` sunt diferite: `saveScheduled` înseamnă „am trimis salvarea”, `saveConfirmed` înseamnă „baza a terminat-o cu succes”.

### 6c. În `onCreate()`: baza și prima rundă

În `onCreate()`, sub linia `updateSpeedButtons(intervalMs);` (de la Laboratorul 6), adăugați:

```java
GameDatabase db = GameDatabase.getInstance(this);
dao = db.gameResultDao();

// Prima runda primeste ID-ul ei inainte sa porneasca bucla.
startNewRound();
```

### 6d. Salvarea la finalul rundei

În acțiunea primită de `GameLoop`, în blocul `if (boardView.isGameOver())`, înlocuiți liniile:

```java
boolean newBest = updateBestScore(boardView.getScore());
showGameOverDialog(newBest);
```

cu:

```java
boolean newBest = updateBestScore(boardView.getScore());

// Capturam rezultatul acum, inainte ca Restart sa reseteze scorul.
captureResult();
saveResult();

showGameOverDialog(newBest);
```

Este același loc în care la Laboratorul 5 am oprit jocul, iar la Laboratorul 6 am verificat recordul. Salvăm **doar aici**: nu la fiecare tick și nu la Home.

### 6e. ID nou la Restart

În `restartGame()`, adăugați `startNewRound();` între `gameLoop.stop();` și `boardView.restartGame();`. Metoda devine:

```java
private void restartGame() {
    Log.d(TAG, "RESTART");
    gameLoop.stop();
    startNewRound();
    boardView.restartGame();
    refreshGameUi();
    gameLoop.start();
}
```

### 6f. Metodele noi

Adăugați în clasă metodele de mai jos, de exemplu după `updateSpeedButtons()`.

**`startNewRound()`**: fiecare rundă primește un ID nou și pornește fără nicio salvare în curs.

```java
// Fiecare runda primeste un ID nou, la inceputul ei.
private void startNewRound() {
    roundId = UUID.randomUUID().toString();
    pendingResult = null;
    saveScheduled = false;
    saveConfirmed = false;
    Log.d(TAG, "RUNDA NOUA: " + roundId);
}
```

**`captureResult()`**: păstrăm rezultatul rundei într-un obiect `GameResult`. `getStatus().name()` dă textul `GAME_OVER` sau `WON`, iar `System.currentTimeMillis()` dă momentul de acum, în milisecunde.

```java
// Rezultatul rundei, cu ID-ul ei si momentul finalului.
private void captureResult() {
    pendingResult = new GameResult(
            roundId,
            boardView.getScore(),
            "puncte",
            boardView.getStatus().name(),
            System.currentTimeMillis()
    );
}
```

**`saveResult()`**: trimite rezultatul spre bază. `if`-ul de la început împiedică pornirea a două salvări în paralel pentru aceeași rundă. `GameDatabase.IO.execute(...)` rulează inserarea pe firul de lucru, iar `runOnUiThread(...)` ne întoarce pe firul principal cu rezultatul.

```java
// Trimitem rezultatul spre baza, pe firul de lucru.
// Flag-ul impiedica a doua programare pentru aceeasi runda.
private void saveResult() {
    if (pendingResult == null || saveScheduled || saveConfirmed) {
        return;
    }

    saveScheduled = true;
    updateSaveStatus();

    GameResult result = pendingResult;
    Log.d(TAG, "SALVARE programata: " + result.roundId + ", scor=" + result.resultValue);

    GameDatabase.IO.execute(() -> {
        try {
            long rowId = dao.insert(result);
            runOnUiThread(() -> onSaveSuccess(result, rowId));
        } catch (Exception e) {
            Log.e(TAG, "SALVARE esuata: " + result.roundId, e);
            runOnUiThread(() -> onSaveError(result));
        }
    });
}
```

**`onSaveSuccess()`** și **`onSaveError()`**: abia aici știm cum s-a terminat salvarea. Primul `if` din fiecare verifică dacă între timp nu s-a apăsat Restart: răspunsul pentru runda veche nu are voie să marcheze runda nouă ca salvată. La eroare păstrăm `pendingResult`, deci butonul „Reîncearcă salvarea” trimite același ID și același rezultat.

```java
// Abia acum stim ca runda este in baza.
private void onSaveSuccess(GameResult result, long rowId) {
    if (rowId == -1) {
        Log.d(TAG, "SALVARE ignorata, runda exista deja: " + result.roundId);
    } else {
        Log.d(TAG, "SALVARE confirmata: rowId=" + rowId);
    }

    if (result != pendingResult) {
        return; // intre timp a inceput alta runda
    }

    saveScheduled = false;
    saveConfirmed = true;
    updateSaveStatus();
}

// Pastram rezultatul si ID-ul; jucatorul poate reincerca.
private void onSaveError(GameResult result) {
    if (result != pendingResult) {
        return;
    }

    saveScheduled = false;
    updateSaveStatus();
}
```

`rowId` este numărul rândului nou din tabelă. Valoarea -1 nu este o eroare: înseamnă că un rând cu același `roundId` exista deja, iar Room l-a păstrat pe cel vechi (`IGNORE` din `GameResultDao`).

**`updateSaveStatus()`**: schimbă textul din dialog după starea salvării și arată butonul de reîncercare doar după o eroare.

```java
// Textul din dialog arata starea salvarii.
private void updateSaveStatus() {
    if (dialogSaveStatus == null) {
        return;
    }

    if (saveConfirmed) {
        dialogSaveStatus.setText(R.string.save_done);
    } else if (saveScheduled) {
        dialogSaveStatus.setText(R.string.save_pending);
    } else {
        dialogSaveStatus.setText(R.string.save_failed);
    }

    boolean failed = !saveConfirmed && !saveScheduled;
    dialogButtonRetrySave.setVisibility(failed ? View.VISIBLE : View.GONE);
}
```

### 6g. Dialogul de final

În `showGameOverDialog()`, chiar **înainte** de linia `AlertDialog dialog = new MaterialAlertDialogBuilder(this)`, adăugați:

```java
dialogSaveStatus = content.findViewById(R.id.dialogSaveStatus);
dialogButtonRetrySave = content.findViewById(R.id.dialogButtonRetrySave);
dialogButtonRetrySave.setOnClickListener(v -> saveResult());
updateSaveStatus();
```

Imediat **după** `.create();`, adăugați:

```java
dialog.setOnDismissListener(d -> {
    dialogSaveStatus = null;
    dialogButtonRetrySave = null;
});
```

Când dialogul se închide, uităm referințele la textul și butonul lui, ca `updateSaveStatus()` să nu mai scrie într-un dialog închis.

**Rulați** și treceți la verificare.

## Verificare

### Pregătire

**1.** Ca istoricul să pornească gol, ștergeți datele aplicației din terminal, cu pachetul vostru. Se șterge și recordul de la Laboratorul 6.

```
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell pm clear ro.so.android.numeprenume
```

Dacă terminalul spune că nu recunoaște comanda, verificați că ați copiat și `&` de la început.

**2.** Porniți aplicația cu **Run**.

**3.** Deschideți Logcat (bara din stânga jos) și scrieți în filtru `tag:Lab07`. Doar `tag:Lab` nu ajunge: atunci apar și linii ale sistemului care conțin „Lab”.

**Cum citiți o linie din Logcat:** după oră apar două numere legate prin cratimă, de exemplu `5467-5564`. Primul este **PID**-ul (procesul aplicației), al doilea este **TID**-ul (firul care a scris linia). Când PID și TID sunt egale, linia a fost scrisă de firul principal. Pe unele versiuni de Android Studio coloana poate fi în alt loc.

În blocurile de mai jos, `...` înseamnă alte linii, iar numerele (ID, scor, PID, TID) diferă la voi.

### 1. Istoricul gol

Apăsați **Istoric**. Ecranul arată „Nu ai partide terminate.”, iar în Logcat:

```
HistoryActivity onCreate
...
ISTORIC citit: 0 partide
```

Uitați-vă la TID: linia `ISTORIC citit` are alt TID decât `HistoryActivity onCreate` (de exemplu `5467-5564` față de `5467-5467`). Înseamnă că citirea a rulat pe firul de lucru, nu pe firul principal.

### 2. Prima partidă

Apăsați **Înapoi la meniu**, apoi **Start joc**. În Logcat apare ID-ul rundei:

```
RUNDA NOUA: e87d3e35-ffb2-4b8e-b735-ee27451d0650
```

Lăsați șarpele să lovească peretele. În dialogul de final apare, sub record, „Salvat în istoric”. Pentru o clipă poate apărea întâi „Se salvează în istoric…”, pentru că salvarea se face în fundal. În Logcat:

```
FINAL: GAME_OVER, scor=0
RECORD NOU: 0
SALVARE programata: e87d3e35-ffb2-4b8e-b735-ee27451d0650, scor=0
SALVARE confirmata: rowId=1
```

`SALVARE programata` înseamnă „am trimis salvarea”. `SALVARE confirmata` înseamnă „baza a terminat-o”. Doar a doua dovedește că runda este în bază.

### 3. Încă două runde, una cu același scor

Apăsați **Restart**. În Logcat apare alt `RUNDA NOUA`, cu **alt ID**. Jucați până la final: apare `SALVARE confirmata: rowId=2`.

Mai jucați o rundă, încercând să obțineți același scor ca la una dintre rundele de dinainte (cel mai simplu: lăsați din nou șarpele să lovească peretele, cu scor 0). Apare `SALVARE confirmata: rowId=3`.

### 4. Lista

Apăsați **Meniu**, apoi **Istoric**. Apar trei rânduri, de forma:

```
Scor: 0 · Ai pierdut
20.11.2026 14:05
```

Verificați că:

- cea mai nouă partidă este prima;
- cele două partide cu același scor apar ca **două rânduri separate**;
- data și ora sunt cele de acum.

În Logcat apare `ISTORIC citit: 3 partide`.

### 5. Oprire și pornire din nou

1. Opriți aplicația cu **Stop** (pătratul roșu din bara de sus a Android Studio).
2. Porniți-o din nou cu **Run** (triunghiul verde).
3. Apăsați **Istoric**: apar aceleași trei partide.
4. În Logcat, linia `MainActivity PID=...` are **alt număr** decât înainte. Procesul este nou, deci partidele au fost citite din baza de date.

Nu folosiți Home pentru această verificare: procesul poate rămâne pornit. Nu folosiți nici `pm clear`: ar șterge chiar partidele pe care le verificăm.

### 6. Tabela în Database Inspector

Database Inspector arată baza de date a aplicației care rulează în emulator. Aplicația trebuie să fie pornită.

1. **View → Tool Windows → App Inspection**, apoi tab-ul **Database Inspector**.
2. Sus, în lista de procese, alegeți aplicația voastră (`ro.so.android.numeprenume`).
3. În panoul din stânga apare `snake_history.db`. Dați dublu-click pe `game_results`. Vedeți tabela, cu câte un rând pentru fiecare partidă:

| roundId | resultValue | metric | outcome | finishedAt |
|---|---|---|---|---|
| `e87d3e35-ffb2-...` | 0 | puncte | GAME_OVER | 1795089324128 |
| `3422e311-51e7-...` | 1 | puncte | GAME_OVER | 1795089375030 |
| `a8a982c4-0cdb-...` | 0 | puncte | GAME_OVER | 1795089438536 |

`finishedAt` este momentul finalului, în milisecunde de la 1 ianuarie 1970. În aplicație îl transformăm în dată doar când îl afișăm. Tabela `room_master_table` este a lui Room: își ține acolo versiunea bazei. Nu o modificați.

4. Ca să scrieți o interogare, apăsați a doua iconiță de deasupra lui `snake_history.db`, **Open New Query Tab**. Se deschide tab-ul **New Query**. Jos alegeți `snake_history.db`, scrieți interogarea și apăsați **Run**.

Încercați aceste trei interogări:

```sql
SELECT * FROM game_results ORDER BY finishedAt DESC, roundId ASC
```

Este exact interogarea din `GameResultDao`. Rezultatul are aceeași ordine ca lista din aplicație: cele mai noi partide primele.

```sql
SELECT COUNT(*) FROM game_results
```

Numărul de partide salvate.

```sql
SELECT MAX(resultValue) FROM game_results
```

Cel mai mare scor din istoric. Dacă ați pornit cu `pm clear`, este egal cu recordul din meniu, salvat la Laboratorul 6.

**Scrieți interogările fără `;` la final.** Database Inspector pune interogarea voastră în interiorul alteia, iar `;` dă eroarea `syntax error near ";"`.

5. Bifați **Live updates** în tab-ul tabelei `game_results`, apoi jucați o rundă. Rândul nou apare singur în tabel, imediat după „Game Over”.

Nu rulați `UPDATE` sau `DELETE` decât dacă vreți să modificați partidele salvate: schimbările sunt reale. Mai multe interogări, cu explicații, găsiți în [Recapitularea SQL](../Recapitulare_SQL.md).

## Probleme frecvente

| Ce vedeți | Ce verificați |
|---|---|
| Roșu la `@Entity`, `Room` sau `RecyclerView` | Pasul 1 nu este făcut sau nu ați apăsat Sync Now. |
| Sync se oprește cu o eroare de descărcare | Aveți internet? Versiunile sunt scrise exact ca în pasul 1? |
| Aplicația se închide cu `GameDatabase_Impl does not exist` | La `room-compiler` trebuie `annotationProcessor`, nu `implementation`. |
| Aplicația se închide când apăsați Istoric, cu `ActivityNotFoundException` | Lipsește `HistoryActivity` din `AndroidManifest.xml` (pasul 3). |
| Aplicația se închide cu `Cannot access database on the main thread` | Un apel `dao.` este în afara lui `GameDatabase.IO.execute(...)`. |
| Roșu la `R.string.history_title` sau la alt text nou | `strings_lab07.xml` nu este în `res/values`. |
| Eroare `resource color/snake_accent not found` | La voi culorile de la Laboratorul 5 au alt nume. Schimbați-le în layout-urile noi. |
| Roșu la `R.id.dialogSaveStatus` | TextView-ul și butonul din pasul 5 lipsesc sau au alt `id`. |
| Roșu la `GameResult` sau `GameDatabase` | Prima linie din fișierele noi nu are pachetul vostru. |
| Istoricul rămâne gol după o partidă | În Logcat apare `SALVARE programata`? Dacă nu, lipsesc `captureResult()` și `saveResult()` din blocul de final (6d). |
| Apare `SALVARE programata`, dar nu și `SALVARE confirmata` | Căutați în Logcat `SALVARE esuata` și eroarea de sub ea. |
| După Restart, runda nouă nu apare în istoric | Lipsește `startNewRound()` din `restartGame()` (6e). |
| În istoric se salvează scorul 0 în loc de scorul real | `captureResult()` este apelată după Restart, nu la finalul rundei. |
| Nu apare nimic în Logcat | Filtrul nu este `tag:Lab07` sau nu ați schimbat `TAG` (pasul 2). |
| Database Inspector nu arată baza sau scrie „closed” lângă ea | Aplicația trebuie să ruleze. Deschideți o dată ecranul Istoric. |
| Interogarea dă `syntax error near ";"` | Ștergeți `;` de la finalul interogării. |
| `adb` nu este recunoscut | Copiați comanda întreagă, cu `&` și calea completă. |

## Pentru proiect

În jocul vostru faceți același lucru: fiecare rundă terminată se salvează în Room și apare într-un ecran de istoric.

- **Adaptați `GameResult`:** `metric` este unitatea jocului vostru (puncte, secunde, mutări), iar `outcome` sunt stările voastre de final.
- **Salvați doar la finalul rundei**, cum îl definește jocul vostru. De exemplu, la Labirint salvați doar când jucătorul iese din labirint; o rundă abandonată nu se salvează.
- **Capturați rezultatul înainte de Restart**, pentru că Restart resetează scorul sau timpul.
- **Generați un `roundId` nou** la fiecare rundă nouă: la Restart și la un nivel nou.
- **Ecranul de istoric** trebuie să aibă cele patru stări: încărcare, listă cu partide, listă goală și eroare.
- **Verificați** cu Stop + Run și în Database Inspector.

## Predare

În README-ul proiectului vostru scrieți pe scurt ce fișiere ați adăugat sau modificat și ce ați verificat: `SALVARE confirmata`, linia `ISTORIC citit` cu alt TID, istoricul după Stop + Run și tabela `game_results` în Database Inspector.

Faceți câte un commit după fiecare etapă. Fiecare commit trebuie să conțină o aplicație care pornește.

| Etapa | Mesajul commit-ului |
|---|---|
| Gradle, fișierele noi, tag-ul și manifestul (pașii 1–3) | `Lab 7: Room si fisierele noi` |
| Butonul Istoric din meniu (pasul 4) | `Lab 7: ecranul Istoric` |
| Salvarea rundei (pașii 5, 6) și README-ul | `Lab 7: salvarea rundei` |

După fiecare etapă:

```
git status
git add .
git commit -m "Lab 7: ecranul Istoric"
git push
```

La final puneți tag-ul și trimiteți-l pe GitHub:

```
git tag lab-07
git push origin lab-07
```

Pe GitHub verificați că la **Commits** apar toate commit-urile, iar la **Tags** apare `lab-07`. Dacă tag-ul nu apare pe GitHub, nu aveți predarea făcută.
