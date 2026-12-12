# Laborator 10 — Performanță și consum

Lucrați în același proiect. Codul de mai jos se aplică peste **Laboratorul 9 rezolvat**: regulile jocului sunt în `GameEngine`, testate în `GameEngineTest`, iar bucla jocului este în `GameLoop`.

**Ce obțineți:** jocul rămâne la fel. În plus, învățați să **măsurați** cât consumă aplicația (procesor și memorie) și să **dovediți** că jocul nu mai lucrează când nu e pe ecran. Codul nou are doar câteva linii: o metodă în `GameLoop` și două mesaje în Logcat.

## De ce măsurăm

Până acum ne-am întrebat dacă jocul **funcționează**. La Lab 9 am verificat regulile cu teste. Azi ne întrebăm altceva: **cât consumă** jocul și dacă se oprește atunci când nu ne uităm la el.

O aplicație care merge corect, dar mișcă șarpele și în fundal, consumă bateria degeaba. Utilizatorul nu vede nimic pe ecran, dar telefonul se încălzește și se descarcă.

**Pe înțeles:** e ca un robinet. Apa care curge când ești în baie e normală. Apa care curge după ce ai ieșit din baie e risipă. Azi verificăm că am închis robinetul.

Regula de lucru: **nu ghicim, măsurăm**. Alegem un scenariu, îl rulăm, citim valorile și abia apoi tragem o concluzie. Dacă nu găsim nicio problemă, e în regulă: explicăm ce am observat.

## Cuvinte noi

| Cuvânt | Ce înseamnă tehnic | Pe înțeles |
|---|---|---|
| profiling | Observarea resurselor (procesor, memorie, fire) în timp ce aplicația rulează. | Te uiți la bordul mașinii în timp ce conduci. |
| CPU | Procesorul. În Profiler vedeți cât la sută din el folosește aplicația (App) și cât restul telefonului (Others). | Motorul. |
| fir de execuție (thread) | O secvență de instrucțiuni care rulează independent. Aplicația are mai multe: firul principal, firul de desenare, firul pentru Room etc. | Mai mulți bucătari în aceeași bucătărie. |
| firul principal (main) | Firul care desenează ecranul, primește atingerile și rulează bucla jocului (Handler pe `Looper.getMainLooper()`, Lab 4). | Bucătarul-șef. |
| memorie Java (heap) | Memoria în care stau obiectele create cu `new`. | Masa de lucru. |
| garbage collector (GC) | Partea din Android care eliberează automat obiectele de care nu mai avem nevoie. | Cineva care strânge de pe masă farfuriile goale. |
| memory leak (scurgere de memorie) | Obiecte inutile rămân ținute în memorie, iar memoria crește la fiecare repetare și nu mai scade. | Farfurii goale pe care nu le strânge nimeni; masa se umple. |
| ADB | Android Debug Bridge, programul prin care calculatorul trimite comenzi emulatorului sau telefonului. | Telecomanda telefonului. |
| dumpsys | Comandă Android care cere informații de la serviciile sistemului (memorie, CPU, desenare). | Fișa medicală a aplicației. |
| PSS | Proportional Set Size: memoria privată a procesului plus o parte din memoria pe care o împarte cu alte procese. | Chiria ta plus partea ta din cheltuielile blocului. |
| overdraw | Același pixel e desenat de mai multe ori în același cadru. | Vopsești același perete de trei ori, dar se vede doar ultimul strat. |
| wakelock / Doze | Wakelock: aplicația cere să rămână activă o resursă. Doze: Android limitează activitatea din fundal când telefonul stă nefolosit. | Doze e ca modul de noapte al unei clădiri: se sting luminile din birourile goale. |

## Ce avem deja în cod

La Lab 10 nu reparăm nimic: jocul vostru face deja lucrurile bune. Le recunoaștem și le verificăm.

| Ce face | Unde | De la ce laborator |
|---|---|---|
| oprește bucla când jocul nu e pe ecran | `GameActivity.onPause()` apelează `gameLoop.stop()` | Lab 4 |
| `stop()` scoate pasul deja programat din coadă | `handler.removeCallbacks(tick)` în `GameLoop` | Lab 4 |
| pasul nu face nimic dacă bucla e oprită | `if (!running) return;` la începutul lui `tick` | Lab 4 |
| după Game Over bucla nu mai pornește | `if (!engine.isGameOver())` în `onResume()` | Lab 8 |
| pensulele `Paint` sunt create o singură dată | câmpuri `private final Paint` în `BoardView` | Lab 3 |
| baza de date lucrează pe alt fir, nu pe main | `GameDatabase.IO` | Lab 7 |

**De ce contează `onDraw()`:** `onDraw()` rulează la fiecare pas al jocului, de fiecare dată când apelăm `invalidate()`. Dacă am scrie `new Paint()` în `onDraw()`, am crea sute de obiecte pe minut, iar garbage collector-ul ar avea mult de lucru. Asta se vede ca sacadare și consum în plus. De aceea pensulele sunt câmpuri ale clasei.

## Pasul 1. Tag-ul

În toate clasele care au `TAG`, schimbați în:

```java
private static final String TAG = "Lab10";
```

## Pasul 2. `GameLoop.java` — contorul de pași

`GameLoop` numără deja pașii în câmpul `tickCount` (îl vedeți în Logcat ca `TICK 1`, `TICK 2`…). Câmpul este `private`, deci `GameActivity` nu îl poate citi. Adăugăm o metodă care îl returnează.

Deasupra lui `setIntervalMs()` adăugați:

```java
// Laboratorul 10: cati pasi a facut bucla de la creare, pentru diagnostic.
// Daca bucla e oprita corect, numarul nu creste cat timp jocul e in pauza.
public long getTickCount() {
    return tickCount;
}
```

**Ce înseamnă:**

- Este un **getter**: doar citește valoarea, nu schimbă nimic în buclă.
- Tipul este `long`, la fel ca `tickCount`.
- Numărul nu se resetează la Restart: numără toți pașii de la deschiderea ecranului de joc.

## Pasul 3. `GameActivity.java` — PAUZA și REVENIRE

### În `onPause()`

`onPause()` are deja `gameLoop.stop();` și `sounds.stop();`. Imediat **după** `sounds.stop();` adăugați linia cu `PAUZA`. Metoda devine:

```java
@Override
protected void onPause() {
    // Laboratorul 10: oprim bucla si sunetele cand jocul nu mai e pe ecran,
    // ca sa nu consumam procesor si baterie degeaba.
    gameLoop.stop();
    sounds.stop();
    Log.d(TAG, "PAUZA ticks=" + gameLoop.getTickCount());
    super.onPause();
    Log.d(TAG, getClass().getSimpleName() + " onPause");
}
```

### În `onResume()`

Imediat **după** `sounds.start();` și **înainte** de `if (!engine.isGameOver())` adăugați linia cu `REVENIRE`. Metoda devine:

```java
@Override
protected void onResume() {
    super.onResume();
    Log.d(TAG, getClass().getSimpleName() + " onResume");
    sounds.start();

    // Laboratorul 10: valoarea trebuie sa fie aceeasi ca la PAUZA.
    // Daca a crescut, bucla a rulat si cand jocul nu era pe ecran.
    Log.d(TAG, "REVENIRE ticks=" + gameLoop.getTickCount());

    // Pornim bucla doar daca partida inca merge; dupa Game Over nu mai e nevoie.
    if (!engine.isGameOver()) {
        gameLoop.start();
    }
}
```

**Ce înseamnă:**

- `onPause()` și `onResume()` sunt metodele din lifecycle de la **Lab 2**. `onPause()` se apelează când jocul nu mai e în prim-plan (Home, alt ecran, un apel). `onResume()` se apelează când jocul revine pe ecran.
- La `PAUZA` scriem numărul de pași **după** ce am oprit bucla.
- La `REVENIRE` scriem numărul **înainte** să pornim bucla din nou.
- Dacă bucla s-a oprit corect, între cele două momente nu s-a făcut niciun pas, deci **cele două numere sunt egale**. Dacă `REVENIRE` ar fi mai mare, ar însemna că șarpele s-a mișcat în fundal.

**Pe înțeles:** e ca la contorul de kilometri al unei mașini parcate. Notezi cifra când o parchezi și te uiți din nou când te întorci. Dacă cifra a crescut, cineva a condus-o cât ai lipsit.

## Pasul 4. Verificarea în Logcat

1. Rulați aplicația. În Logcat puneți filtrul `tag:Lab10`.
2. Apăsați **Start joc**. Apar `REVENIRE ticks=0`, `START`, `TICK 1`, `TICK 2`…

   `REVENIRE ticks=0` apare și la prima deschidere: `onResume()` rulează și când ecranul jocului se deschide prima dată, iar bucla n-a făcut încă niciun pas.
3. După 1–2 pași apăsați **Home** pe emulator (cercul ○ din bara emulatorului). Apar `STOP`, `PAUZA ticks=…`, `GameActivity onPause`, `GameActivity onStop`.
4. Așteptați **10–20 de secunde**. În Logcat **nu** mai apare niciun `TICK`.
5. Reveniți la joc din aplicațiile recente (pătratul □ din bara emulatorului, apoi click pe joc). Apar `onRestart`, `onStart`, `onResume`, `REVENIRE ticks=…`, `START` și din nou `TICK`, continuând numărătoarea.

![PAUZA și REVENIRE în Logcat](img/1-logcat-pauza-revenire.png)

În captură, jocul a stat în fundal **27 de secunde** (de la 04:16:32 la 04:16:59). `PAUZA ticks=10` și `REVENIRE ticks=10`: în tot acest timp bucla n-a făcut niciun pas. După revenire continuă cu `TICK 11`.

Șarpele lovește peretele după câteva secunde. Dacă partida se termină înainte de Home, apăsați **Restart** și reluați. După Game Over bucla e oprită oricum, deci nu se mai vede diferența.

**Ce s-ar întâmpla fără `gameLoop.stop()`:** încercați, ca exercițiu, să comentați linia `gameLoop.stop();` din `onPause()`. Rulați și repetați pașii: după Home, `TICK`-urile continuă în Logcat, iar la revenire `REVENIRE ticks` e mai mare decât `PAUZA ticks` (de multe ori partida e deja pierdută). Apoi **puneți linia înapoi**.

## Pasul 5. Profiler: CPU, fire și memorie

Profiler-ul arată în timp real cât lucrează procesorul pentru aplicație și câtă memorie ocupă.

1. Rulați jocul pe emulator.
2. **View → Tool Windows → Profiler**.
3. În stânga alegeți procesul vostru (de exemplu `ro.so.android.numeprenume`). În dreapta, la **Tasks**, alegeți **View Live Telemetry**.

![Profiler: alegerea procesului și View Live Telemetry](img/2-profiler-home.png)

**PID** este numărul procesului, același ca în Logcat. **Debuggable** înseamnă că rulați build-ul de debug, pornit din Android Studio. Interfața poate diferi puțin între versiunile de Android Studio.

### Ce vedeți pe ecran, de sus în jos

| Zonă | Ce arată |
|---|---|
| banda de sus | ecranele aplicației și starea lor din lifecycle; punctele roz sunt atingerile voastre |
| **LIVE_CPU** | verde (**App**) = procesorul folosit de joc; gri (**Others**) = restul telefonului; linia punctată = numărul de fire |
| **THREADS** | un rând pentru fiecare fir; dreptunghi **verde** = firul lucra în acel moment; **gri** = firul există, dar doarme |
| **MEMORY** | memoria procesului, pe tipuri, suprapuse de jos în sus |

Firele pe care le vedeți:

| Fir | Ce face |
|---|---|
| `d.alexandraluca` (la voi finalul pachetului vostru, tăiat) | firul principal: desenează ecranul și rulează bucla jocului |
| `RenderThread` | trimite cadrele desenate către placa grafică |
| `ADB-JDWP Connection` | legătura cu Android Studio, prin care merg debuggerul și Profiler-ul |
| `FinalizerDaemon`, `FinalizerWatchdog` | fire ale sistemului care ajută la eliberarea obiectelor |
| `HeapTaskDaemon` | garbage collector-ul |
| `Jit thread pool` | compilează codul care rulează des, ca să meargă mai repede |
| `AudioTrack` | sunetele din `GameSounds` (Lab 5) |
| `pool-…-thread-1` | firul `GameDatabase.IO` (Lab 7), apare când salvăm sau citim din Room |

Culorile de la **MEMORY**: albastru deschis = **Java** (obiectele noastre), albastru închis = **Native** (biblioteci scrise în C/C++), verde = **Code** (codul aplicației și al bibliotecilor încărcate), gri = **Others** (restul procesului).

### Scenariul: joc, Home, revenire

![Profiler: joc activ, Home și revenire](img/3-profiler-joc-si-home.png)

- **GameActivity – stopped – saved** (stânga): după Home, activitatea nu mai e pe ecran, iar Android i-a salvat starea (Lab 2).
- **GameActivity** cu bandă verde (dreapta): activitatea e din nou pe ecran, `onResume()`.
- La **THREADS**, pe rândurile `d.alexandraluca` și `RenderThread`: blocurile verzi apar cât timp jucați (la fiecare pas motorul mută șarpele și tabla se redesenează). În perioada în care jocul e în fundal, rândurile sunt gri.
- **Memoria** rămâne aproape la același nivel. Crește puțin când se deschide un ecran nou, pentru că se încarcă și codul lui, apoi stă pe loc.

**Nu cerem 0 % CPU în pauză.** Sistemul mai face lucruri pentru aplicație. Ne interesează să dispară activitatea regulată a jocului. Un vârf scurt nu e neapărat o problemă: poate fi pornirea aplicației sau salvarea unei partide în Room.

### Ecranul deschis, dar jocul oprit

![Profiler: Game Over, nimic nu lucrează](img/4-profiler-game-over.png)

Aici ecranul jocului e deschis (bara verde **GameActivity**), dar partida s-a terminat. **App 0 %**, toate rândurile de la THREADS sunt gri, iar memoria e o linie dreaptă. Bucla e oprită după Game Over, nimic nu se mișcă, deci nu e nimic de redesenat. Așa arată o aplicație care nu consumă degeaba, chiar dacă e deschisă.

### Memoria: cum recunoașteți un memory leak

Deschideți **Istoric** de câteva ori și reveniți în meniu. Prima deschidere crește puțin memoria: se încarcă lucruri noi, e normal. O **problemă** ar fi dacă memoria ar crește la **fiecare** deschidere și n-ar mai scădea niciodată. Curba urcă și coboară și din cauza garbage collector-ului.

Memoria **nu** ajunge la zero după Home: procesul rămâne pornit. Android îl închide doar când are nevoie de memorie.

## Pasul 6. ADB și dumpsys

Deschideți **Terminal** în Android Studio (jos, sau **View → Tool Windows → Terminal**). Emulatorul și jocul rulează.

Terminalul din Android Studio este PowerShell și de obicei nu cunoaște comanda `adb`. Scrieți **o dată** linia de mai jos. Ea adaugă folderul SDK-ului în care se află `adb.exe` la lista de foldere în care PowerShell caută comenzi. Merge până închideți terminalul.

```
$env:Path += ";$env:LOCALAPPDATA\Android\Sdk\platform-tools"
```

Dacă SDK-ul vostru e în alt loc, îl găsiți în fișierul `local.properties` din proiect, la `sdk.dir`.

Comenzile, pe rând (înlocuiți `NUME_PACHET` cu `applicationId`-ul vostru din `app/build.gradle.kts`):

| Comandă | Ce afișează |
|---|---|
| `adb devices` | dispozitivele conectate, de exemplu `emulator-5554   device` |
| `adb shell getprop ro.product.model` | modelul dispozitivului |
| `adb shell getprop ro.build.version.release` | versiunea Android |
| `adb shell pidof NUME_PACHET` | PID-ul procesului, un număr |
| `adb logcat -v time "Lab10:D" "*:S"` | doar mesajele cu tag-ul `Lab10` (oprire cu Ctrl+C) |
| `adb shell dumpsys meminfo NUME_PACHET` | memoria procesului; citiți linia **TOTAL PSS** |
| `adb shell dumpsys cpuinfo` | cât a lucrat procesorul pentru fiecare proces |
| `adb shell dumpsys gfxinfo NUME_PACHET` | statistici despre desenarea cadrelor |

**Exercițiu:** rulați `adb shell pidof NUME_PACHET`, apăsați Home și rulați din nou. Numărul e același: **procesul rămâne pornit**, chiar dacă bucla e oprită.

Când comparați măsurători, folosiți mereu aceeași valoare (de exemplu **TOTAL PSS**) și aceeași unitate.

## Pasul 7. Overdraw (opțional)

1. Pe emulator activați **Developer options**: **Settings → About emulated device** și apăsați de 7 ori pe **Build number**.
2. **Settings → System → Developer options → Debug GPU overdraw → Show overdraw areas**.
3. Deschideți jocul.

| Culoare | Pixelul a fost desenat |
|---|---|
| fără culoare | o dată |
| albastru | de 2 ori |
| verde | de 3 ori |
| roz | de 4 ori |
| roșu | de 5 ori sau mai mult |

Culorile **nu** sunt procente de baterie: arată doar de câte ori s-a desenat un pixel. Overdraw apare când fundalul ferestrei, al layout-ului și al tablei se suprapun. Dacă găsiți un fundal care nu se vede deloc, îl puteți scoate și verificați din nou aspectul. La final puneți opțiunea înapoi pe **Off**.

## Raportul de măsurare

Scrieți un raport scurt (în README-ul proiectului vostru sau într-un fișier separat):

| Ce notați | Exemplu |
|---|---|
| dispozitiv și versiune Android | Pixel 10 Pro (emulator), Android 17 |
| commit / build | tag-ul `lab-10`, build debug |
| instrument | Android Studio Profiler, View Live Telemetry |
| metrica și unitatea | CPU App (%) **sau** memorie (MB) |
| scenariul | 30 s joc activ, 30 s după Home, 30 s după revenire; repetat de 3 ori |
| valorile | ce ați citit în fiecare etapă |
| verificarea opririi | `PAUZA ticks` și `REVENIRE ticks` din Logcat |
| interpretarea | ce înseamnă valorile; dacă ați găsit o problemă și cum ați rezolvat-o |
| telefon real | pe ce telefon ați verificat aplicația și ce ați observat |

Reguli pentru măsurători:

- Alegeți **o singură** metrică: CPU **sau** memorie.
- Păstrați același dispozitiv și aceleași condiții. Nu comparați o măsurătoare pe emulator cu una pe telefon.
- Măsurarea principală o puteți face pe emulator, dar verificați aplicația și pe un **telefon real** (al vostru, împrumutat sau din laborator) și precizați asta separat.
- Dacă nu găsiți nicio problemă, nu e obligatoriu să schimbați codul. Explicați ce ați observat.

## În jocul vostru

- Găsiți echivalentul buclei (Handler, `Runnable`, timer, animație) și verificați că se oprește în `onPause()` și pornește în `onResume()`.
- Adăugați un contor ca `getTickCount()` și mesajele `PAUZA` / `REVENIRE` în Logcat.
- Dacă jocul este pe ture (fără buclă), nu introduceți o buclă artificială: descrieți ce se întâmplă la fiecare mutare și măsurați memoria la navigări repetate.
- Dacă folosiți senzori, dezînregistrați-i în `onPause()`.
- Verificați că în `onDraw()` nu creați obiecte noi (`new Paint()`, `new Rect()`).

## Greșeli frecvente

| Ce vedeți | Cauza | Ce faceți |
|---|---|---|
| `REVENIRE ticks` mai mare decât `PAUZA ticks` | bucla nu e oprită în `onPause()` | apelați `gameLoop.stop()` în `onPause()` |
| `TICK` continuă după Home | `stop()` nu scoate pasul programat | `handler.removeCallbacks(tick)` în `stop()` |
| `PAUZA ticks` nu apare deloc | linia e în altă metodă sau filtrul Logcat e greșit | verificați `onPause()` și filtrul `tag:Lab10` |
| `cannot find symbol getTickCount` | metoda nu e în `GameLoop` sau e scrisă diferit | Pasul 2 |
| `adb : The term 'adb' is not recognized` | PowerShell nu știe unde e `adb.exe` | linia `$env:Path += …` din Pasul 6 |
| Profiler-ul nu arată procesul | aplicația nu rulează sau e alt emulator selectat | porniți jocul și alegeți dispozitivul corect |
| memoria crește la fiecare deschidere de ecran și nu scade | posibil memory leak | căutați obiecte ținute în câmpuri `static` sau listeneri nedezînregistrați |

## Predare

```
git add .
git commit -m "Lab 10: contor de pasi pentru verificarea pauzei"
git push
git tag lab-10
git push origin lab-10
```
