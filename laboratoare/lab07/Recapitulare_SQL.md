# Recapitulare SQL

Această recapitulare vă ajută la Laboratorul 7 și la proiect. Pornește de la zero și ajunge până la interogările pe care le folosim în Room. Toate exemplele folosesc tabela `game_results` din laborator.

**Unde exersați:** în Android Studio, în **Database Inspector**, cu aplicația pornită. Pașii sunt în [README-ul Laboratorului 7](starter/README.md#6-tabela-în-database-inspector), la Verificare, punctul 6. În Database Inspector scrieți interogările **fără `;` la final**.

## Cuprins

1. [Ce este o bază de date](#1-ce-este-o-bază-de-date)
2. [Tipuri de date](#2-tipuri-de-date)
3. [Cheia primară și NULL](#3-cheia-primară-și-null)
4. [Crearea tabelei: CREATE TABLE](#4-crearea-tabelei-create-table)
5. [Cele patru operații: CRUD](#5-cele-patru-operații-crud)
6. [INSERT: adăugarea rândurilor](#6-insert-adăugarea-rândurilor)
7. [SELECT: citirea](#7-select-citirea)
8. [WHERE: alegerea rândurilor](#8-where-alegerea-rândurilor)
9. [ORDER BY și LIMIT: ordinea și numărul de rânduri](#9-order-by-și-limit-ordinea-și-numărul-de-rânduri)
10. [Funcții de calcul: COUNT, SUM, AVG, MIN, MAX](#10-funcții-de-calcul-count-sum-avg-min-max)
11. [GROUP BY și HAVING: rezultate pe grupe](#11-group-by-și-having-rezultate-pe-grupe)
12. [Date și ore](#12-date-și-ore)
13. [UPDATE: modificarea rândurilor](#13-update-modificarea-rândurilor)
14. [DELETE: ștergerea rândurilor](#14-delete-ștergerea-rândurilor)
15. [Mai multe tabele: JOIN](#15-mai-multe-tabele-join)
16. [SQL în Room](#16-sql-în-room)
17. [Ordinea părților unei interogări](#17-ordinea-părților-unei-interogări)
18. [Greșeli frecvente](#18-greșeli-frecvente)
19. [Exerciții](#19-exerciții)
20. [Fișă rezumat](#20-fișă-rezumat)

## 1. Ce este o bază de date

O bază de date păstrează informații organizat, ca să le putem salva, căuta și sorta. Datele rămân salvate și după ce aplicația se închide.

Cel mai ușor este să vă gândiți la o foaie de calcul (Excel):

| Foaie de calcul | Bază de date |
|---|---|
| o foaie | o **tabelă** |
| capul de tabel | **coloanele**: ce informații păstrăm |
| un rând completat | un **rând** (o înregistrare) |

Tabela din Laboratorul 7 se numește `game_results`. Fiecare rând este o partidă terminată. În toată recapitularea folosim aceste cinci partide de exemplu:

| roundId | resultValue | metric | outcome | finishedAt |
|---|---|---|---|---|
| r1 | 3 | puncte | GAME_OVER | 1795089000000 |
| r2 | 7 | puncte | GAME_OVER | 1795089060000 |
| r3 | 0 | puncte | GAME_OVER | 1795089120000 |
| r4 | 7 | puncte | GAME_OVER | 1795089180000 |
| r5 | 95 | puncte | WON | 1795089240000 |

Ce înseamnă fiecare coloană:

| Coloană | Ce păstrează |
|---|---|
| `roundId` | ID-ul rundei. În aplicație este un text lung, de exemplu `e87d3e35-ffb2-...`; aici l-am scurtat la `r1`, `r2`... |
| `resultValue` | rezultatul: scorul |
| `metric` | unitatea rezultatului: `puncte` |
| `outcome` | cum s-a terminat runda: `GAME_OVER` (pierdută) sau `WON` (câștigată) |
| `finishedAt` | momentul finalului, în milisecunde de la 1 ianuarie 1970 |

**SQL** (*Structured Query Language*) este limbajul cu care lucrăm cu baza de date. O comandă SQL se numește **interogare**.

**SQLite** este baza de date inclusă în Android. Toată baza stă într-un singur fișier, la noi `snake_history.db`. Alte baze de date, cum este MySQL, rulează pe un server separat. Limbajul SQL este aproape același.

## 2. Tipuri de date

Fiecare coloană are un tip. SQLite are cinci:

| Tip SQLite | Ce păstrează | Din Java vine din |
|---|---|---|
| `INTEGER` | numere întregi | `int`, `long`, `boolean` (salvat ca 0 sau 1) |
| `REAL` | numere cu zecimale | `float`, `double` |
| `TEXT` | text | `String` |
| `BLOB` | date binare, de exemplu o imagine | `byte[]` |
| `NULL` | lipsa unei valori | un `String` sau alt obiect care este `null` |

SQLite nu are un tip special pentru dată și oră. De aceea salvăm momentul ca număr (`long` în Java, `INTEGER` în bază) și îl transformăm în dată doar când îl afișăm.

## 3. Cheia primară și NULL

**Cheia primară** (`PRIMARY KEY`) este coloana care identifică unic fiecare rând. Două rânduri nu pot avea aceeași cheie primară. La noi este `roundId`.

De ce nu scorul? Pentru că două partide pot avea același scor. În tabelul de mai sus, `r2` și `r4` au amândouă 7, dar sunt partide diferite.

**NULL** înseamnă „nu există valoare”. Nu este același lucru cu 0 sau cu textul gol `''`:

- `resultValue = 0` înseamnă că scorul a fost 0;
- `metric = NULL` ar însemna că nu știm unitatea.

`NOT NULL` la o coloană înseamnă că valoarea nu are voie să lipsească.

## 4. Crearea tabelei: CREATE TABLE

O tabelă se creează cu `CREATE TABLE`. Pentru clasa `GameResult`, Room scrie pentru noi:

```sql
CREATE TABLE game_results (
    roundId TEXT NOT NULL,
    resultValue INTEGER NOT NULL,
    metric TEXT,
    outcome TEXT,
    finishedAt INTEGER NOT NULL,
    PRIMARY KEY (roundId)
)
```

Comparați cu clasa Java:

| În `GameResult.java` | În tabelă |
|---|---|
| `@Entity(tableName = "game_results")` | `CREATE TABLE game_results` |
| `@PrimaryKey @NonNull public String roundId;` | `roundId TEXT NOT NULL` și `PRIMARY KEY (roundId)` |
| `public int resultValue;` | `resultValue INTEGER NOT NULL` (un `int` nu poate fi `null`) |
| `public String metric;` | `metric TEXT` (un `String` poate fi `null`) |
| `public long finishedAt;` | `finishedAt INTEGER NOT NULL` |

Puteți vedea comanda scrisă de Room chiar în Database Inspector:

```sql
SELECT sql FROM sqlite_master WHERE name = 'game_results'
```

Room scrie numele între ghilimele întoarse, de exemplu `` `roundId` ``. Este același lucru.

Noi nu scriem `CREATE TABLE` în aplicație: îl scrie Room. Nu rulați nici `DROP TABLE`, care șterge tabela cu tot ce conține.

## 5. Cele patru operații: CRUD

Aproape tot ce facem cu o bază de date intră în patru operații. Se numesc pe scurt **CRUD**:

| Operația | În SQL | Ce face | În Room |
|---|---|---|---|
| **C**reate (creează) | `INSERT` | adaugă rânduri noi | `@Insert` |
| **R**ead (citește) | `SELECT` | citește rânduri | `@Query("SELECT ...")` |
| **U**pdate (modifică) | `UPDATE` | schimbă valori în rânduri existente | `@Update` sau `@Query("UPDATE ...")` |
| **D**elete (șterge) | `DELETE` | șterge rânduri | `@Delete` sau `@Query("DELETE ...")` |

În Laboratorul 7 folosim două: `INSERT` la finalul rundei și `SELECT` în ecranul Istoric.

## 6. INSERT: adăugarea rândurilor

```sql
INSERT INTO game_results (roundId, resultValue, metric, outcome, finishedAt)
VALUES ('r6', 12, 'puncte', 'GAME_OVER', 1795089300000)
```

Se citește: „adaugă în `game_results`, în coloanele acestea, valorile acestea”. Valorile sunt în aceeași ordine ca și coloanele.

- **Textul** se scrie între apostrofuri: `'puncte'`, `'GAME_OVER'`.
- **Numerele** se scriu fără apostrofuri: `12`, `1795089300000`.

**Dacă cheia primară există deja**, inserarea normală dă eroare:

```sql
INSERT INTO game_results (roundId, resultValue, metric, outcome, finishedAt)
VALUES ('r1', 4, 'puncte', 'GAME_OVER', 1795089300000)
```

```
UNIQUE constraint failed: game_results.roundId
```

Putem spune dinainte ce se întâmplă la un astfel de conflict:

| Varianta | Ce face |
|---|---|
| `INSERT OR IGNORE` | păstrează rândul vechi și nu face nimic |
| `INSERT OR REPLACE` | șterge rândul vechi și pune rândul nou |

În `GameResultDao` am scris `@Insert(onConflict = OnConflictStrategy.IGNORE)`. Room transformă asta în `INSERT OR IGNORE`. Când inserarea este ignorată, metoda `insert` întoarce -1.

## 7. SELECT: citirea

### Toate coloanele, toate rândurile

```sql
SELECT * FROM game_results
```

`*` înseamnă „toate coloanele”. Fără alte condiții primim toate rândurile, adică toată tabela de la secțiunea 1.

### Doar anumite coloane

Scrieți coloanele dorite, separate prin virgulă:

```sql
SELECT resultValue, outcome FROM game_results
```

| resultValue | outcome |
|---|---|
| 3 | GAME_OVER |
| 7 | GAME_OVER |
| 0 | GAME_OVER |
| 7 | GAME_OVER |
| 95 | WON |

`SELECT` alege **coloanele**. Rândurile le alegem cu `WHERE`, la secțiunea următoare.

### Alt nume pentru o coloană: AS

```sql
SELECT resultValue AS scor, outcome AS final FROM game_results
```

| scor | final |
|---|---|
| 3 | GAME_OVER |
| 7 | GAME_OVER |
| ... | ... |

`AS` schimbă doar numele afișat în rezultat. Tabela rămâne la fel.

### Fără valori repetate: DISTINCT

```sql
SELECT DISTINCT resultValue FROM game_results
```

| resultValue |
|---|
| 3 |
| 7 |
| 0 |
| 95 |

Scorul 7 apare o singură dată, deși există două partide cu 7.

## 8. WHERE: alegerea rândurilor

`WHERE` păstrează doar rândurile care respectă o condiție.

```sql
SELECT * FROM game_results WHERE outcome = 'WON'
```

| roundId | resultValue | metric | outcome | finishedAt |
|---|---|---|---|---|
| r5 | 95 | puncte | WON | 1795089240000 |

### Operatori de comparare

| Operator | Înseamnă | Exemplu |
|---|---|---|
| `=` | egal | `resultValue = 7` |
| `!=` sau `<>` | diferit | `outcome != 'WON'` |
| `>` și `<` | mai mare, mai mic | `resultValue > 5` |
| `>=` și `<=` | mai mare sau egal, mai mic sau egal | `resultValue >= 3` |

```sql
SELECT * FROM game_results WHERE resultValue > 5
```

Rezultat: `r2` (7), `r4` (7) și `r5` (95).

În SQL egalitatea se scrie cu un singur `=`. SQLite acceptă și `==`, dar alte baze de date nu.

### Mai multe condiții: AND, OR, NOT

| Operator | Înseamnă |
|---|---|
| `AND` | ambele condiții sunt adevărate |
| `OR` | măcar una dintre condiții este adevărată |
| `NOT` | condiția este falsă |

```sql
SELECT * FROM game_results WHERE resultValue >= 3 AND outcome = 'GAME_OVER'
```

Rezultat: `r1` (3), `r2` (7) și `r4` (7). `r5` are 95, dar este `WON`, deci nu intră.

```sql
SELECT * FROM game_results WHERE resultValue = 0 OR resultValue = 95
```

Rezultat: `r3` (0) și `r5` (95).

Când amestecați `AND` și `OR`, puneți paranteze, ca să fie clar ce se verifică întâi:

```sql
SELECT * FROM game_results WHERE outcome = 'GAME_OVER' AND (resultValue = 0 OR resultValue = 7)
```

### Interval: BETWEEN

```sql
SELECT * FROM game_results WHERE resultValue BETWEEN 3 AND 7
```

Rezultat: `r1` (3), `r2` (7) și `r4` (7). `BETWEEN` include și capetele: este același lucru cu `resultValue >= 3 AND resultValue <= 7`.

### Listă de valori: IN

```sql
SELECT * FROM game_results WHERE roundId IN ('r1', 'r3')
```

Rezultat: `r1` și `r3`. Este mai scurt decât `roundId = 'r1' OR roundId = 'r3'`.

### Text asemănător: LIKE

```sql
SELECT * FROM game_results WHERE outcome LIKE 'game%'
```

Rezultat: toate partidele `GAME_OVER`.

| Semn în `LIKE` | Înseamnă | Exemplu |
|---|---|---|
| `%` | oricâte caractere, chiar zero | `'game%'`: începe cu „game” |
| `_` | exact un caracter | `'r_'`: `r` urmat de un singur caracter |

În SQLite, `LIKE` nu ține cont de litere mari și mici pentru literele fără diacritice: `'game%'` găsește și `GAME_OVER`. Operatorul `=` ține cont.

### Valori lipsă: IS NULL

```sql
SELECT * FROM game_results WHERE metric IS NULL
```

La noi nu întoarce niciun rând, pentru că toate partidele au unitatea completată.

Pentru `NULL` folosiți `IS NULL` și `IS NOT NULL`, nu `= NULL`. Condiția `metric = NULL` nu este niciodată adevărată, deci întoarce mereu zero rânduri, fără nicio eroare.

## 9. ORDER BY și LIMIT: ordinea și numărul de rânduri

Fără `ORDER BY`, baza nu promite nicio ordine. Dacă ordinea contează, o scriem.

```sql
SELECT * FROM game_results ORDER BY resultValue DESC
```

| roundId | resultValue | ... |
|---|---|---|
| r5 | 95 | ... |
| r2 | 7 | ... |
| r4 | 7 | ... |
| r1 | 3 | ... |
| r3 | 0 | ... |

- `ASC`: crescător (de la mic la mare, de la vechi la nou). Este varianta implicită, dacă nu scrieți nimic.
- `DESC`: descrescător (de la mare la mic, de la nou la vechi).

### Mai multe criterii

`r2` și `r4` au același scor. Ca să știm cine vine primul, adăugăm al doilea criteriu, după virgulă:

```sql
SELECT * FROM game_results ORDER BY resultValue DESC, finishedAt ASC
```

Întâi după scor, descrescător. La scor egal, după moment, crescător: `r2` înaintea lui `r4`.

Așa este scrisă și interogarea din `GameResultDao`:

```sql
SELECT * FROM game_results ORDER BY finishedAt DESC, roundId ASC
```

„Toate partidele, cele mai noi primele. Dacă două s-au terminat în aceeași milisecundă, le ordonăm după `roundId`, ca ordinea să fie mereu aceeași.”

### Doar primele rânduri: LIMIT

```sql
SELECT resultValue FROM game_results ORDER BY resultValue DESC LIMIT 3
```

| resultValue |
|---|
| 95 |
| 7 |
| 7 |

Cele mai bune trei scoruri. `LIMIT` vine mereu după `ORDER BY`.

`OFFSET` sare peste primele rânduri. E util pentru pagini: `LIMIT 2 OFFSET 2` înseamnă „rândurile 3 și 4”.

```sql
SELECT roundId, resultValue FROM game_results ORDER BY finishedAt DESC LIMIT 2 OFFSET 2
```

Rezultat: `r3` (0) și `r2` (7).

## 10. Funcții de calcul: COUNT, SUM, AVG, MIN, MAX

Aceste funcții transformă multe rânduri într-o singură valoare.

| Funcție | Ce calculează |
|---|---|
| `COUNT(*)` | câte rânduri sunt |
| `SUM(coloana)` | suma valorilor |
| `AVG(coloana)` | media |
| `MIN(coloana)` | cea mai mică valoare |
| `MAX(coloana)` | cea mai mare valoare |

```sql
SELECT COUNT(*) AS partide, MAX(resultValue) AS maxim, MIN(resultValue) AS minim,
       AVG(resultValue) AS medie, SUM(resultValue) AS total
FROM game_results
```

| partide | maxim | minim | medie | total |
|---|---|---|---|---|
| 5 | 95 | 0 | 22.4 | 112 |

Le puteți combina cu `WHERE`. Câte partide au scorul 0?

```sql
SELECT COUNT(*) FROM game_results WHERE resultValue = 0
```

Rezultat: `1`.

**Legătura cu Laboratorul 6:** `MAX(resultValue)` este cel mai mare scor din istoric. Recordul din SharedPreferences ar trebui să fie egal cu el, dacă ambele au pornit de la zero.

**Atenție la tabela goală:** `COUNT(*)` dă 0, dar `MAX`, `MIN`, `AVG` și `SUM` dau `NULL`, pentru că nu au din ce calcula.

## 11. GROUP BY și HAVING: rezultate pe grupe

`GROUP BY` împarte rândurile în grupe după o coloană și calculează câte un rezultat pentru fiecare grupă.

Câte partide am pierdut și câte am câștigat?

```sql
SELECT outcome, COUNT(*) AS partide FROM game_results GROUP BY outcome
```

| outcome | partide |
|---|---|
| GAME_OVER | 4 |
| WON | 1 |

`HAVING` filtrează **grupele**, după calcul. Ce scoruri apar de mai multe ori?

```sql
SELECT resultValue, COUNT(*) AS partide FROM game_results GROUP BY resultValue HAVING COUNT(*) > 1
```

| resultValue | partide |
|---|---|
| 7 | 2 |

Diferența dintre ele:

- `WHERE` alege **rândurile**, înainte de grupare;
- `HAVING` alege **grupele**, după calcul.

## 12. Date și ore

`finishedAt` este un număr, de exemplu `1795089000000`. Îl transformăm în dată lizibilă cu `datetime`:

```sql
SELECT roundId, datetime(finishedAt / 1000, 'unixepoch', 'localtime') AS data FROM game_results
```

| roundId | data |
|---|---|
| r1 | 2026-11-19 13:50:00 |
| r2 | 2026-11-19 13:51:00 |
| ... | ... |

Pe bucăți:

- `finishedAt / 1000` transformă milisecundele în secunde;
- `'unixepoch'` spune că numărul înseamnă secunde de la 1 ianuarie 1970;
- `'localtime'` folosește fusul orar al telefonului sau al emulatorului. Fără el, ora este cea UTC (în România, cu 2 ore mai puțin iarna).

Cu `strftime` alegeți singuri forma datei, ca în aplicație:

```sql
SELECT roundId, strftime('%d.%m.%Y %H:%M', finishedAt / 1000, 'unixepoch', 'localtime') AS data FROM game_results
```

| roundId | data |
|---|---|
| r1 | 19.11.2026 13:50 |
| ... | ... |

| Cod în `strftime` | Înseamnă |
|---|---|
| `%d` | ziua |
| `%m` | luna |
| `%Y` | anul |
| `%H` | ora (0–23) |
| `%M` | minutul |

În aplicație facem același lucru în Java, cu `SimpleDateFormat("dd.MM.yyyy HH:mm")` din `GameResultAdapter`.

## 13. UPDATE: modificarea rândurilor

```sql
UPDATE game_results SET resultValue = 13 WHERE roundId = 'r6'
```

Se citește: „în `game_results`, pune `resultValue = 13` la rândul cu `roundId = 'r6'`”. Pentru mai multe coloane, le separați prin virgulă: `SET resultValue = 13, outcome = 'WON'`.

> **Atenție:** fără `WHERE`, `UPDATE` modifică **toate rândurile** din tabelă.

Un obicei bun: scrieți întâi un `SELECT` cu același `WHERE`. Dacă arată exact rândurile pe care vreți să le schimbați, înlocuiți `SELECT * FROM` cu `UPDATE ... SET`.

## 14. DELETE: ștergerea rândurilor

```sql
DELETE FROM game_results WHERE roundId = 'r6'
```

Șterge doar rândul `r6`.

> **Atenție:** `DELETE FROM game_results`, fără `WHERE`, șterge **toate partidele**. Ștergerea nu se poate anula.

Același obicei bun: întâi `SELECT` cu același `WHERE`, apoi `DELETE`.

În Database Inspector, `UPDATE` și `DELETE` modifică datele reale ale aplicației din emulator.

## 15. Mai multe tabele: JOIN

În Laboratorul 7 avem o singură tabelă. În proiect s-ar putea să aveți două tabele legate între ele. De exemplu, la un joc cu niveluri:

`levels`

| levelId | name |
|---|---|
| 1 | Ușor |
| 2 | Greu |

`maze_results`

| roundId | levelId | seconds |
|---|---|---|
| m1 | 1 | 42 |
| m2 | 2 | 95 |
| m3 | 1 | 37 |

`maze_results` nu repetă numele nivelului. Păstrează doar `levelId`, care trimite spre `levels`. Ca să le vedem împreună, folosim `JOIN`:

```sql
SELECT maze_results.roundId, levels.name, maze_results.seconds
FROM maze_results
JOIN levels ON maze_results.levelId = levels.levelId
```

| roundId | name | seconds |
|---|---|---|
| m1 | Ușor | 42 |
| m2 | Greu | 95 |
| m3 | Ușor | 37 |

`ON` spune cum se potrivesc rândurile: după `levelId`. Când două tabele au coloane cu același nume, scriem `tabela.coloana`.

Cel mai bun timp pe fiecare nivel (aici mai puțin înseamnă mai bine, deci `MIN`):

```sql
SELECT levels.name, MIN(maze_results.seconds) AS record
FROM maze_results
JOIN levels ON maze_results.levelId = levels.levelId
GROUP BY levels.name
```

| name | record |
|---|---|
| Greu | 95 |
| Ușor | 37 |

## 16. SQL în Room

În Room nu scriem SQL pentru orice:

- **`@Insert`**, **`@Update`** și **`@Delete`**: Room scrie singur SQL-ul, din câmpurile obiectului primit.
- **`@Query("...")`**: scriem noi SQL-ul. Așa citim, numărăm sau ștergem după o condiție.

Câteva exemple de metode pe care le puteți adăuga în `GameResultDao`:

```java
// Toate partidele, cele mai noi primele (cea din laborator).
@Query("SELECT * FROM game_results ORDER BY finishedAt DESC, roundId ASC")
List<GameResult> getAll();

// Cate partide avem.
@Query("SELECT COUNT(*) FROM game_results")
int count();

// Cel mai mare scor. Integer, nu int: daca tabela e goala, primim null.
@Query("SELECT MAX(resultValue) FROM game_results")
Integer getBestScore();

// Partidele cu scor cel putin minScore.
@Query("SELECT * FROM game_results WHERE resultValue >= :minScore ORDER BY finishedAt DESC")
List<GameResult> getAtLeast(int minScore);

// Sterge tot istoricul.
@Query("DELETE FROM game_results")
void deleteAll();
```

**Parametrii:** `:minScore` din SQL este înlocuit cu valoarea parametrului `minScore` al metodei. Numele trebuie să fie identice. Nu lipiți valori în textul interogării cu `+`: Room are nevoie de interogarea scrisă dinainte, ca s-o verifice.

**Verificarea la compilare:** Room verifică fiecare `@Query` când compilați. Dacă scrieți greșit numele unei coloane, de exemplu `resultValu`, proiectul nu se compilează, iar eroarea spune ce coloană nu există. E mai bine așa decât ca aplicația să se oprească la rulare.

**Interogări pe mai multe rânduri în Java:** dacă împărțiți interogarea cu `+`, lăsați un spațiu la capătul fiecărei bucăți:

```java
@Query("SELECT * FROM game_results " +
       "ORDER BY finishedAt DESC, roundId ASC")
```

Fără spațiul de după `game_results`, Java lipește textele în `game_resultsORDER` și interogarea nu mai este corectă.

**Firul de lucru:** orice metodă din DAO se apelează în `GameDatabase.IO.execute(...)`, nu pe firul principal.

## 17. Ordinea părților unei interogări

Părțile unui `SELECT` se scriu mereu în această ordine. Le puteți lăsa pe cele de care nu aveți nevoie, dar nu le puteți schimba ordinea.

```sql
SELECT    coloanele
FROM      tabela
WHERE     condiția pentru rânduri
GROUP BY  coloana după care grupăm
HAVING    condiția pentru grupe
ORDER BY  ordinea
LIMIT     câte rânduri
```

Exemplu cu aproape toate:

```sql
SELECT outcome, COUNT(*) AS partide
FROM game_results
WHERE resultValue > 0
GROUP BY outcome
HAVING COUNT(*) >= 1
ORDER BY partide DESC
LIMIT 5
```

## 18. Greșeli frecvente

| Ce scrieți | Ce se întâmplă | Corect |
|---|---|---|
| `WHERE outcome = WON` | eroare `no such column: WON`: fără apostrofuri, `WON` pare numele unei coloane | `WHERE outcome = 'WON'` |
| `WHERE outcome = "WON"` | SQLite îl acceptă, dar ghilimelele duble sunt pentru nume de coloane și tabele; alte baze de date dau eroare | `WHERE outcome = 'WON'` |
| `WHERE metric = NULL` | nicio eroare, dar mereu zero rânduri | `WHERE metric IS NULL` |
| `... game_results" + "ORDER BY ...` | textele se lipesc: `game_resultsORDER`, eroare de sintaxă | lăsați un spațiu la capăt: `game_results "` |
| `;` la final, în Database Inspector | eroare `syntax error near ";"` | scrieți interogarea fără `;` |
| `UPDATE` sau `DELETE` fără `WHERE` | se schimbă sau se șterg **toate** rândurile | verificați întâi cu `SELECT` și același `WHERE` |
| `ORDER BY` înainte de `WHERE` | eroare de sintaxă | ordinea de la secțiunea 17 |
| `SELECT` fără `ORDER BY` | ordinea poate fi oricare | scrieți `ORDER BY` când ordinea contează |
| scorul ținut ca `String` în Java (coloană `TEXT`) | sortarea merge alfabetic: `'10'` vine înaintea lui `'7'` | numerele ca `int` sau `long` (coloană `INTEGER`) |

## 19. Exerciții

Încercați-le în Database Inspector, pe tabela `game_results` a voastră. Rezultatele vor fi altele decât în exemple, pentru că depind de partidele jucate. Soluțiile sunt sub fiecare exercițiu: apăsați pe „Soluție”.

**1.** Afișați toate partidele câștigate.

<details>
<summary>Soluție</summary>

```sql
SELECT * FROM game_results WHERE outcome = 'WON'
```

Dacă n-ați câștigat nicio partidă, rezultatul este gol. Nu este o greșeală.

</details>

**2.** Afișați doar scorul și momentul finalului, cele mai noi partide primele.

<details>
<summary>Soluție</summary>

```sql
SELECT resultValue, finishedAt FROM game_results ORDER BY finishedAt DESC
```

</details>

**3.** Afișați cele mai bune 3 scoruri.

<details>
<summary>Soluție</summary>

```sql
SELECT resultValue FROM game_results ORDER BY resultValue DESC LIMIT 3
```

</details>

**4.** Câte partide au scorul 0?

<details>
<summary>Soluție</summary>

```sql
SELECT COUNT(*) FROM game_results WHERE resultValue = 0
```

</details>

**5.** Care este scorul mediu?

<details>
<summary>Soluție</summary>

```sql
SELECT AVG(resultValue) FROM game_results
```

</details>

**6.** Câte partide ați pierdut și câte ați câștigat?

<details>
<summary>Soluție</summary>

```sql
SELECT outcome, COUNT(*) AS partide FROM game_results GROUP BY outcome
```

</details>

**7.** Afișați fiecare partidă cu data în forma `19.11.2026 13:50`.

<details>
<summary>Soluție</summary>

```sql
SELECT roundId, resultValue, strftime('%d.%m.%Y %H:%M', finishedAt / 1000, 'unixepoch', 'localtime') AS data
FROM game_results
ORDER BY finishedAt DESC
```

</details>

**8.** Afișați partidele cu scor între 5 și 10, cele mai noi primele.

<details>
<summary>Soluție</summary>

```sql
SELECT * FROM game_results WHERE resultValue BETWEEN 5 AND 10 ORDER BY finishedAt DESC
```

</details>

**9.** Ce scoruri ați obținut de mai multe ori?

<details>
<summary>Soluție</summary>

```sql
SELECT resultValue, COUNT(*) AS partide FROM game_results GROUP BY resultValue HAVING COUNT(*) > 1
```

</details>

**10.** Scrieți în `GameResultDao` o metodă care întoarce numărul de partide câștigate.

<details>
<summary>Soluție</summary>

```java
@Query("SELECT COUNT(*) FROM game_results WHERE outcome = 'WON'")
int countWon();
```

O apelați ca pe celelalte metode din DAO: în `GameDatabase.IO.execute(...)`.

</details>

**11.** (Modifică datele.) Ștergeți partidele cu scorul 0, apoi verificați că nu mai există.

<details>
<summary>Soluție</summary>

Întâi vedeți ce se va șterge:

```sql
SELECT * FROM game_results WHERE resultValue = 0
```

Apoi ștergeți:

```sql
DELETE FROM game_results WHERE resultValue = 0
```

Verificați:

```sql
SELECT COUNT(*) FROM game_results WHERE resultValue = 0
```

Rezultatul trebuie să fie 0. Deschideți apoi ecranul Istoric din aplicație: partidele șterse nu mai apar.

</details>

## 20. Fișă rezumat

| Vreau să... | Scriu |
|---|---|
| citesc tot | `SELECT * FROM game_results` |
| citesc doar unele coloane | `SELECT resultValue, outcome FROM game_results` |
| aleg rândurile | `... WHERE resultValue > 5` |
| combin condiții | `... WHERE a = 1 AND (b = 2 OR c = 3)` |
| caut un interval | `... WHERE resultValue BETWEEN 3 AND 7` |
| caut într-o listă | `... WHERE roundId IN ('r1', 'r3')` |
| caut text asemănător | `... WHERE outcome LIKE 'game%'` |
| caut valori lipsă | `... WHERE metric IS NULL` |
| sortez | `... ORDER BY finishedAt DESC` |
| iau primele N rânduri | `... ORDER BY resultValue DESC LIMIT 3` |
| număr rândurile | `SELECT COUNT(*) FROM game_results` |
| calculez maxim, minim, medie, sumă | `MAX(...)`, `MIN(...)`, `AVG(...)`, `SUM(...)` |
| calculez pe grupe | `... GROUP BY outcome` |
| filtrez grupele | `... GROUP BY resultValue HAVING COUNT(*) > 1` |
| afișez data | `datetime(finishedAt / 1000, 'unixepoch', 'localtime')` |
| adaug un rând | `INSERT INTO game_results (...) VALUES (...)` |
| modific | `UPDATE game_results SET resultValue = 13 WHERE roundId = 'r6'` |
| șterg | `DELETE FROM game_results WHERE roundId = 'r6'` |
| leg două tabele | `... JOIN levels ON maze_results.levelId = levels.levelId` |
