# Laborator 11 — Firebase și clasamentul online

Lucrați în același proiect. Codul de mai jos se aplică peste **Laboratorul 10 rezolvat**: regulile sunt în `GameEngine`, istoricul este în Room, iar la Game Over rezultatul este capturat și salvat local.

**Ce obțineți:** jocul rămâne la fel și merge în continuare fără internet. În plus, recordul fiecărui jucător se salvează **online**, iar un ecran nou arată **clasamentul** primilor 20 de jucători.

Laboratorul are două părți:

1. **Configurarea Firebase**, în browser și în Gradle. Este descrisă pas cu pas, cu capturi, în [Lab11_Configurare_Firebase.pdf](../Lab11_Configurare_Firebase.pdf).
2. **Codul**, descris în acest fișier.

## De ce avem nevoie de un server

Până acum, tot ce am construit trăiește pe un singur telefon: recordul în SharedPreferences (Lab 6) și istoricul în Room (Lab 7). Ca să comparăm scorurile între telefoane, datele trebuie să ajungă într-un loc comun, pe internet.

**Firebase** este un set de servicii Google care ne dă acest loc gata făcut. Nu scriem și nu pornim niciun server.

**Pe înțeles:** Room este caietul vostru, pe care îl țineți în ghiozdan. Firestore este avizierul de pe hol, pe care îl văd toți.

| | Local | Online |
|---|---|---|
| Ce ținem | regulile, runda, istoricul (Room), recordul și setările | identitatea jucătorului și recordul lui |
| Merge fără internet | da | nu |
| Dacă se strică | jocul nu mai merge | doar clasamentul lipsește |

Regula laboratorului: **jocul merge și fără internet**. Clasamentul este un lucru în plus, nu o condiție ca să putem juca.

## Cuvinte noi

| Cuvânt | Ce înseamnă tehnic | Pe înțeles |
|---|---|---|
| backend | Serverul și serviciile la care aplicația ajunge prin rețea. | Bucătăria unui restaurant: voi vedeți doar farfuria. |
| autentificare | Stabilește **cine** face cererea. | Arăți legitimația. |
| autorizare | Stabilește **ce are voie** să facă acea identitate. | Ce uși îți deschide cardul. |
| autentificare anonimă | Firebase creează un cont fără email și fără parolă. | Un număr de ordine primit la intrare. |
| UID | Șirul unic al contului. Identifică o instalare, nu o persoană: alt telefon sau reinstalare înseamnă alt UID. | Numărul de pe bilețel. |
| Firestore | Baza de date online. Nu are tabele, ci colecții și documente. | Un dulap cu dosare. |
| colecție | Un grup de documente. La Snake: `snake_scores`. | Un dosar. |
| document | O înregistrare cu câmpuri. La noi are ca nume UID-ul, deci un singur document pentru fiecare jucător. | O fișă din dosar. |
| callback | Un obiect cu două metode, apelat când vine răspunsul: una pentru succes, una pentru eroare. | Lași numărul de telefon și ești sunat. |
| asincron | Cererea pleacă, iar codul merge mai departe fără să aștepte răspunsul. | Comanzi și te așezi la masă. |
| tranzacție | Citirea și scrierea reușesc împreună sau deloc. | Verifici soldul și plătești dintr-o singură mișcare. |
| Security Rules | Reguli verificate pe server la fiecare cerere venită din aplicație. | Paznicul de la fiecare ușă. |

## Cum luați fișierele

Din terminalul proiectului:

```
cd ../so-android-resurse
git pull
```

Fișierele sunt în `so-android-resurse/laboratoare/lab11`. După `git pull`, închideți terminalul și deschideți unul nou, în proiectul vostru.

| Fișier | Unde îl puneți |
|---|---|
| `starter/java/OnlineScores.java` | `app/src/main/java/ro/so/android/numeprenume/` |
| `starter/java/OnlineScore.java` | același folder |
| `starter/java/LeaderboardActivity.java` | același folder |
| `starter/java/LeaderboardAdapter.java` | același folder |
| `starter/res/layout/activity_leaderboard.xml` | `app/src/main/res/layout/` |
| `starter/res/values/strings_lab11.xml` | `app/src/main/res/values/` |
| `starter/firestore.rules` | în rădăcina proiectului; conținutul lui se lipește în Firebase Console |

În cele patru fișiere Java schimbați prima linie cu pachetul vostru.

## Pasul 1. Configurarea Firebase

Urmați [Lab11_Configurare_Firebase.pdf](../Lab11_Configurare_Firebase.pdf), pașii 1–8:

- creați proiectul Firebase și înregistrați aplicația cu `applicationId`-ul vostru;
- puneți `google-services.json` în folderul `app`;
- adăugați Firebase în Gradle și permisiunea INTERNET în manifest;
- activați autentificarea **Anonymous**;
- creați baza de date **Firestore** în production mode;
- publicați regulile din `firestore.rules`.

Fără `google-services.json` în folderul `app`, proiectul **nu se compilează**. De aceea configurarea vine înaintea codului.

## Pasul 2. Tag-ul

În toate clasele care au `TAG`, schimbați în:

```java
private static final String TAG = "Lab11";
```

## Pasul 3. Fișierele noi

Copiați cele patru clase, layout-ul și textele, ca în tabelul de mai sus.

| Clasă | Ce face |
|---|---|
| `OnlineScores` | Singura clasă care vorbește cu Firebase: autentificare, trimiterea scorului, citirea clasamentului. |
| `OnlineScore` | Un rând din clasament: UID-ul și scorul. |
| `LeaderboardActivity` | Ecranul cu clasamentul: încărcare, listă, listă goală, eroare și butonul Reîncarcă. |
| `LeaderboardAdapter` | Leagă lista de `RecyclerView`. Este același tipar ca `GameResultAdapter` de la Lab 7. |

`LeaderboardAdapter` folosește layout-ul de rând de la Lab 7, `item_game_result.xml`, cu id-urile `textResultTitle` și `textResultDate`. Layout-urile folosesc culoarea `snake_text_muted` și textul `back_to_menu`, pe care le aveți din laboratoarele trecute. Dacă la voi au alt nume, schimbați-l în fișierele copiate.

## Pasul 4. `AndroidManifest.xml` — ecranul nou

Orice activitate trebuie declarată în manifest (Lab 2). Lângă celelalte activități adăugați:

```xml
<activity
    android:name=".LeaderboardActivity"
    android:exported="false" />
```

Permisiunea INTERNET ați pus-o la Pasul 1, din PDF. Verificați că este deasupra tag-ului `<application>`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

## Pasul 5. `activity_main.xml` — butonul din meniu

Sub butonul **Istoric** adăugați:

```xml
<!-- Laboratorul 11: deschide clasamentul online. -->
<Button
    android:id="@+id/buttonLeaderboard"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginTop="16dp"
    android:text="@string/open_leaderboard" />
```

## Pasul 6. `MainActivity.java` — autentificarea și butonul

Lângă celelalte câmpuri ale clasei adăugați:

```java
// Laboratorul 11: legatura cu Firebase.
private final OnlineScores onlineScores = new OnlineScores();
```

În `onCreate()`, după listener-ul butonului Istoric, adăugați:

```java
Button buttonLeaderboard = findViewById(R.id.buttonLeaderboard);

buttonLeaderboard.setOnClickListener(view -> {
    Log.d(TAG, "Deschidem LeaderboardActivity");

    Intent intent = new Intent(
            MainActivity.this,
            LeaderboardActivity.class
    );

    startActivity(intent);
});

signInAnonymously();
```

Sub `onCreate()` adăugați metoda:

```java
// Laboratorul 11: ne autentificam anonim la pornire, in fundal.
// Butonul Start nu asteapta raspunsul: jocul merge si fara internet.
private void signInAnonymously() {
    onlineScores.signIn(new OnlineScores.Callback<String>() {
        @Override
        public void onSuccess(String uid) {
            Log.d(TAG, "AUTH: suntem autentificati, uid=" + uid);
        }

        @Override
        public void onError(Exception e) {
            Log.d(TAG, "AUTH: fara cont online acum; jocul merge local");
        }
    });
}
```

**Ce înseamnă:**

- La deschiderea meniului pornim autentificarea **în fundal**. Butonul Start nu așteaptă răspunsul.
- `signIn()` primește un **callback**. Firebase apelează `onSuccess` când are UID-ul sau `onError` dacă nu a reușit, de exemplu fără internet.
- La eroare scriem doar un mesaj în Logcat. Jocul merge mai departe, local.

## Pasul 7. `dialog_game_over.xml` — starea trimiterii online

Sub butonul `dialogButtonRetrySave` adăugați:

```xml
<!-- Laboratorul 11: starea trimiterii online, separata de salvarea locala. -->
<TextView
    android:id="@+id/dialogOnlineStatus"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:layout_marginTop="4dp"
    android:textColor="@color/snake_text_muted"
    android:textSize="13sp" />

<!-- Apare doar daca trimiterea online a esuat. -->
<Button
    android:id="@+id/dialogButtonRetryOnline"
    style="@style/Widget.Material3.Button.TextButton"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/online_retry"
    android:visibility="gone" />
```

Dialogul are acum două rânduri de stare: unul pentru salvarea în istoric (Room, Lab 7) și unul pentru trimiterea online.

## Pasul 8. `GameActivity.java` — trimiterea scorului

### 8.1 Câmpurile

Sub `private Button dialogButtonRetrySave;` adăugați:

```java
// Laboratorul 11: trimiterea online, separata de salvarea locala in Room.
private final OnlineScores onlineScores = new OnlineScores();
private boolean onlineSending;     // cererea a plecat, asteptam raspunsul
private boolean onlineConfirmed;   // serverul a confirmat
private TextView dialogOnlineStatus;
private Button dialogButtonRetryOnline;
```

### 8.2 La Game Over

În bucla jocului, în blocul `if (engine.isGameOver())`, imediat după `saveResult();` adăugați:

```java
// Laboratorul 11: acelasi rezultat capturat pleaca si spre clasament.
sendOnline();
```

### 8.3 La începutul unei runde noi

În `startNewRound()`, sub `saveConfirmed = false;` adăugați:

```java
onlineSending = false;
onlineConfirmed = false;
```

### 8.4 Metodele noi

Deasupra metodei `showGameOverDialog()` adăugați:

```java
// Laboratorul 11: trimitem scorul capturat la final, nu scorul curent al motorului.
// Dupa Restart, motorul are deja scorul 0; rezultatul capturat ramane cel corect.
// Flag-urile impiedica doua trimiteri pentru aceeasi runda.
private void sendOnline() {
    if (pendingResult == null || onlineSending || onlineConfirmed) {
        return;
    }

    onlineSending = true;
    updateOnlineStatus();

    GameResult result = pendingResult;

    onlineScores.submitScore(result.resultValue, new OnlineScores.Callback<Boolean>() {
        @Override
        public void onSuccess(Boolean isNewRecord) {
            if (result != pendingResult) {
                return; // intre timp a inceput alta runda
            }

            onlineSending = false;
            onlineConfirmed = true;
            updateOnlineStatus();
        }

        @Override
        public void onError(Exception e) {
            if (result != pendingResult) {
                return;
            }

            // Pastram rezultatul; jucatorul poate reincerca din dialog.
            onlineSending = false;
            updateOnlineStatus();
        }
    });
}

// "Salvat in istoric" si "Confirmat online" sunt stari diferite.
private void updateOnlineStatus() {
    if (dialogOnlineStatus == null) {
        return;
    }

    if (onlineConfirmed) {
        dialogOnlineStatus.setText(R.string.online_done);
    } else if (onlineSending) {
        dialogOnlineStatus.setText(R.string.online_pending);
    } else {
        dialogOnlineStatus.setText(R.string.online_failed);
    }

    boolean failed = !onlineConfirmed && !onlineSending;
    dialogButtonRetryOnline.setVisibility(failed ? View.VISIBLE : View.GONE);
}
```

### 8.5 În `showGameOverDialog()`

După primul `updateSaveStatus();` din metodă (cel de dinaintea lui `AlertDialog dialog`) adăugați:

```java
dialogOnlineStatus = content.findViewById(R.id.dialogOnlineStatus);
dialogButtonRetryOnline = content.findViewById(R.id.dialogButtonRetryOnline);
dialogButtonRetryOnline.setOnClickListener(v -> sendOnline());
updateOnlineStatus();
```

În `dialog.setOnDismissListener(...)`, sub `dialogButtonRetrySave = null;` adăugați:

```java
dialogOnlineStatus = null;
dialogButtonRetryOnline = null;
```

**Ce înseamnă:**

- Trimitem **rezultatul capturat** la final (`pendingResult`, de la Lab 7), nu scorul curent din `GameEngine`. După Restart, motorul are deja scorul 0.
- `onlineSending` și `onlineConfirmed` spun unde suntem: cererea a plecat sau serverul a confirmat. Tot ele împiedică trimiterea de două ori a aceleiași runde.
- `if (result != pendingResult)`: răspunsul poate veni după ce jucătorul a apăsat Restart. Atunci nu mai este al rundei curente și îl ignorăm.
- „Salvat în istoric” și „Confirmat online” sunt **stări diferite**. Prima înseamnă că rezultatul este în Room, pe telefon. A doua înseamnă că serverul a confirmat.
- Dacă trimiterea eșuează, rezultatul rămâne păstrat și apare butonul **Reîncearcă trimiterea**.

**Pe înțeles:** e ca o scrisoare. O copie rămâne la voi în sertar (Room). Originalul pleacă prin poștă (Firebase) și abia confirmarea de primire vă spune că a ajuns.

## Ce face `OnlineScores`, pe părți

Nu trebuie să scrieți nimic aici; citiți și înțelegeți.

### Callback-ul

```java
public interface Callback<T> {
    void onSuccess(T value);

    void onError(Exception e);
}
```

Răspunsul de la server nu vine imediat. Cine cere ceva dă un `Callback` și este anunțat mai târziu. Este aceeași idee ca la Room (Lab 7), unde citeam pe alt fir și actualizam ecranul după aceea. Firebase apelează callback-urile pe **firul principal**, deci putem schimba interfața direct din ele.

### Autentificarea anonimă

```java
FirebaseUser user = auth.getCurrentUser();

if (user != null) {
    callback.onSuccess(user.getUid());
    return;
}

auth.signInAnonymously()
```

Dacă există deja un cont pe telefon, îi folosim UID-ul. Dacă nu, cerem unul nou. Prima dată este nevoie de internet; apoi Firebase ține minte contul.

### Tranzacția de record

```java
DocumentSnapshot snapshot = tx.get(ref);
Long previous = snapshot.getLong("score");

if (previous == null || candidate > previous) {
    Map<String, Object> values = new HashMap<>();
    values.put("score", candidate);
    values.put("updatedAt", FieldValue.serverTimestamp());
    tx.set(ref, values);
    return true;
}

return false;
```

- Documentul este `snake_scores/{uid}`: numele lui este UID-ul jucătorului.
- Citim recordul vechi și scriem **doar dacă** scorul nou este mai mare. Tranzacția leagă citirea de scriere.
- `updatedAt` este pus de server (`serverTimestamp()`), nu de ceasul telefonului.
- Firestore poate rula acest cod **de mai multe ori**, dacă documentul s-a schimbat între timp. De aceea aici doar comparăm și scriem: nu schimbăm scorul jocului și nu atingem interfața.

### Citirea clasamentului

```java
db.collection(COLLECTION)
        .orderBy("score", Query.Direction.DESCENDING)
        .limit(TOP_LIMIT)
        .get(Source.SERVER)
```

`orderBy` ordonează după scor, de la cel mai mare. `limit` cere cel mult 20 de documente. `Source.SERVER` cere date proaspete: fără internet primim eroare, nu date vechi.

Citim o singură dată, la deschiderea ecranului, și apoi doar la **Reîncarcă**. Nu citim la fiecare pas al jocului: fiecare citire este o cerere pe rețea.

## Pasul 9. Verificarea

1. Rulați aplicația pe emulator, cu filtrul `tag:Lab11` în Logcat. Emulatorul trebuie să aibă internet.
2. La pornire apare `AUTH: suntem autentificati, uid=...`.
3. Apăsați **Start joc** și lăsați partida să se termine. Apar `SALVARE confirmata` (Room) și apoi `ONLINE trimis: scor=..., record nou=true`. În dialog scrie „Salvat în istoric” și „Confirmat online”.
4. Apăsați **Restart** și pierdeți cu un scor mai mic. Apare `record nou=false`: recordul nu a fost înlocuit.

![Logcat: salvarea locală și trimiterea online](img/1-logcat-online.png)

5. Din meniu deschideți **Clasament online**. În Logcat apare `CLASAMENT citit: 1 jucatori`, iar pe ecran rândul vostru, cu „Tu” dedesubt.

![Ecranul Clasament online](img/2-clasament.png)

6. În Firebase Console, la **Firestore → Data**, apare colecția, cu **un singur document** pentru voi, oricâte partide ați jucat.

![Documentul din Firestore](img/3-firestore-data.png)

7. Porniți modul avion pe emulator și jucați o partidă. Jocul merge, iar în dialog scrie „Netrimis online.”, cu butonul **Reîncearcă trimiterea**. Opriți modul avion și apăsați butonul.

De pe alt telefon sau alt emulator apare **al doilea rând** în clasament: fiecare instalare are alt UID.

## În jocul vostru

- Creați-vă **propriul** proiect Firebase. Nu folosiți `google-services.json` al altcuiva.
- În `OnlineScores` schimbați `COLLECTION` cu numele colecției voastre, de exemplu `flappy_scores`. Același nume trebuie să fie și în reguli.
- În reguli schimbați scorul maxim cu cel al jocului vostru. Tabelul din PDF arată ce se potrivește la fiecare joc din listă.
- Dacă la voi câștigă rezultatul **mai mic** (timp sau mutări): în tranzacție comparați cu `candidate < previous`, citiți clasamentul cu `Query.Direction.ASCENDING`, iar în reguli puneți `<`. Trimiteți rezultatul doar când runda s-a terminat cu victorie.
- `score` trebuie să fie număr întreg. Timpul îl salvați în secunde întregi.
- Schimbați în `LeaderboardActivity`, `GameActivity` și `MainActivity` numele claselor și id-urile cu cele din jocul vostru.

## Greșeli frecvente

Greșelile de configurare sunt în PDF, la „Dacă ceva nu merge”. Cele de cod:

| Ce vedeți | Cauza | Ce faceți |
|---|---|---|
| `cannot find symbol OnlineScores` | fișierul nu este în pachetul vostru sau prima linie are alt pachet | Pasul 3 |
| `Unresolved reference` la `R.id.buttonLeaderboard` sau `R.id.dialogOnlineStatus` | lipsește elementul din layout | Pașii 5 și 7 |
| aplicația se închide la **Clasament online** | `LeaderboardActivity` nu este în manifest | Pasul 4 |
| `ONLINE esuat` cu `PERMISSION_DENIED` | numele colecției din cod diferă de cel din reguli sau scorul trece de maximul din reguli | verificați `COLLECTION` și regulile |
| „Netrimis online.” la fiecare partidă | emulatorul nu are internet sau Anonymous nu este activat | PDF, pașii 6 și 9 |
| clasamentul arată mereu eroare | regulile nu sunt publicate sau nu există internet | PDF, pasul 8 |
| în Firestore apar mai multe documente pentru voi | ați reinstalat aplicația sau ați șters datele: UID nou | este normal |
| scorul trimis este 0 după Restart | trimiteți `engine.getScore()` în loc de rezultatul capturat | folosiți `pendingResult` |

## Predare

```
git add .
git commit -m "Lab 11: configurare Firebase si autentificare anonima"
git add .
git commit -m "Lab 11: record online si clasament"
git push
git tag lab-11
git push origin lab-11
```

`google-services.json` poate fi în repository-ul vostru privat: nu este o parolă. Baza de date este protejată de reguli.
