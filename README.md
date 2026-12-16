# Aplikacija za recepte

Spletna aplikacija za shranjevanje, pregledovanje, urejanje in brisanje receptov.
Zaledje je narejeno v Spring Boot, obličje v Reactu, podatki pa so shranjeni v podatkovni bazi PostgreSQL.

## Člani skupine:
- Sven Smiljanić
- Žak Lipič
- Luka Orešnik

Program: Informatika in podatkovne tehnologije (IPT) <br>
Predmet: Razvoj informacijskih sistemov (RIS) <br>

---
## Kazalo

- [Vizija projekta](#vizija-projekta)
- [Besednjak](#besednjak)
- [Diagram primerov uporabe](#diagram-primerov-uporabe)
- [Razredni diagram](#razredni-diagram)
1. [O projektu](#1-o-projektu)
2. [Uporabljene tehnologije](#2-uporabljene-tehnologije)
3. [Struktura projekta](#3-struktura-projekta)
4. [Navodila za nameščanje in zagon](#4-navodila-za-nameščanje-in-zagon)
5. [Navodila za razvijalce](#5-navodila-za-razvijalce)
6. [Standardi kodiranja](#6-standardi-kodiranja)
7. [Testiranje](#7-testiranje)

---
## Vizija projekta
### Opis rešitve
Aplikacija za recepte je spletno mesto, kjer uporabniki delijo recepte in se o njih pogovarjajo. Namenjena je predvsem študentom in drugim začetnikom v kuhinji, ki si pripravljajo vsakdanje obroke in želijo najti preproste recepte. Na veliko spletnih straneh je pred samim receptom treba prebrati dolge uvode in oglase. Zato želimo preprosto stran, kjer je recept takoj viden in kjer lahko drugi uporabniki pod njim pustijo komentar ali ga všečkajo. Gost lahko recepte samo pregleduje, registriran uporabnik pa recepte objavlja in sodeluje v komentarjih. Administrator skrbi, da vsebina ostane primerna.

### Ključne funkcionalnosti
- ogled receptov in filtriranje po kategorijah,
- objava lastnih receptov z določitvijo kategorije,
- komentiranje receptov,
- všečkanje receptov in lestvica 10 najbolj všečkanih receptov,
- urejanje in brisanje lastnih receptov,
- administrator briše recepte in komentarje, ki kršijo pravila.

### Obseg rešitve in omejitve
Aplikacija je spletna in namenjena objavi besedilnih receptov. Slik, videoposnetkov, zasebnih sporočil med uporabniki in ocen z zvezdicami v prvi različici ni. Komentarji so predvideni za prijavljene uporabnike. Za vsebino skrbi administrator, avtomatskega filtriranja besedila ni. Uporabniški računi, registracija, prijava in odjava že delujejo (vloge: gost, registriran uporabnik, administrator). Omejitev funkcij glede na vlogo se uvaja postopoma: dodajanje receptov zahteva prijavo, urejanje, brisanje in všečkanje pa so trenutno dostopni vsem.

## Besednjak

| Izraz                     | Razlaga |
|---------------------------|---|
| **Recept**                | Zapis, ki opisuje pripravo določene jedi. V aplikaciji vsebuje ime, kratek opis, seznam sestavin, navodila za pripravo in predvideni čas priprave. |
| **Ime recepta**           | Naziv jedi, po katerem uporabnik prepozna recept; uporablja se tudi pri iskanju. |
| **Opis recepta**          | Kratek povzetek jedi, ki uporabniku pomaga oceniti, ali ga recept zanima. |
| **Sestavina**             | Živilo ali drug element, potreben za pripravo jedi. Pri receptu je naveden skupaj s količino. |
| **Količina sestavine**    | Mere ali število enot posamezne sestavine, potrebne za pripravo recepta, na primer 200 g ali 2 kosa. |
| **Porcije**               | Število oseb, za katere so zapisane osnovne količine sestavin v receptu. |
| **Ciljne porcije**        | Število oseb, za katere uporabnik želi preračunati prikazane količine sestavin. |
| **Navodila za pripravo**  | Zaporedje korakov, ki uporabnika vodi od priprave sestavin do dokončane jedi. |
| **Čas priprave**          | Predvideno število minut, potrebnih za pripravo jedi po receptu. |
| **Gost**                  | Obiskovalec, ki nima uporabniškega računa ali ni prijavljen. Lahko pregleduje in išče recepte, za funkcije, ki zahtevajo prijavo, pa se mora registrirati oziroma prijaviti. |
| **Registriran uporabnik** | Uporabnik z ustvarjenim računom, ki je prijavljen v aplikacijo. Lahko dodaja, ureja in briše svoje recepte ter recepte všečka in komentira. |
| **Administrator**         | Uporabnik s posebnimi skrbniškimi pravicami za upravljanje vsebine aplikacije in pomoč pri njenem delovanju. |
| **Všečkanje**             | Dejanje, s katerim prijavljen uporabnik označi recept kot priljubljenega. Število všečkov je prikazano ob receptu; s ponovnim pritiskom lahko uporabnik svoj všeček odstrani. |
| **Kategorija recepta**    | Skupina, v katero spada recept, ena od fiksnih skupin: predjed, glavna jed, priloga, juha, sladica ali pijača. Uporabnik jo izbere ob dodajanju recepta, po njej pa lahko gost ali registriran uporabnik recepte tudi filtrira. |
| **Komentar**              | Besedilo, ki ga prijavljen uporabnik napiše pod receptom, da z drugimi deli mnenje ali nasvet. Komentar je viden vsem obiskovalcem, administrator pa ga lahko izbriše, če krši pravila. |

---

## Diagram primerov uporabe
![DPU](docs/DPU.png)

- [Primeri uporabe](docs/PrimeriUporabe.md)
- [Uporabniške zgodbe in sprejemni kriteriji (Vaja 6)](docs/user-stories.md)
- [Uporabniške zgodbe in sprejemni kriteriji (Vaja 8)](docs/user-stories_v2.md)
- [Scrum načrt in EPIC ocena za US-08 (Vaja 10)](docs/scrum_v1.md)
---

## Razredni diagram

Diagram prikazuje razrede, ki so v aplikaciji dejansko implementirani (zaledje v paketu `recepti` in Reactova komponenta `App`). Vloge iz diagrama primerov uporabe so v kodi uresničene kot polje `vloga` v razredu `Uporabnik`: gost ni prijavljen (nima računa), registriran uporabnik ima vlogo `UPORABNIK`, administrator pa `ADMINISTRATOR`. Fiksni seznam kategorij je konstanta `KATEGORIJE` v `ReceptiNadzorna`.

```mermaid
classDiagram
    direction TB

    class BackendApplication {
        +main(args) void
    }

    class Recepti {
        <<entiteta>>
        -long id
        -String ime
        -String opis
        -String sestavine
        -String navodila
        -int cas_priprave
        -Integer porcije
        -String kategorija
        -Integer vseckov
        +getPorcije() int
        +setPorcije(porcije) void
        +getVseckov() int
        +setVseckov(vseckov) void
    }

    class ReceptiRepository {
        <<vmesnik>>
        +findByImeContainingIgnoreCaseOrSestavineContainingIgnoreCase(ime, sestavine, pageable) Page
        +najdiNajboljVseckane(pageable) List
        +najdiPoKategorijiInIskanju(kategorija, iskanje, pageable) Page
    }

    class ReceptiNadzorna {
        <<kontroler /api/recepti>>
        -List KATEGORIJE
        -String BREZ_KATEGORIJE
        +pridobiVseRecepte() List
        +pridobiKategorije() List
        +pridobiStran(iskanje, kategorija, stran, velikost) Page
        +pridobiTopVseckane() List
        +pridobiRecept(id) ResponseEntity
        +dodajRecept(glava, recept) ResponseEntity
        +posodobiRecept(id, noviPodatki) ResponseEntity
        +dodajVseck(id) ResponseEntity
        +odstraniVseck(id) ResponseEntity
        +izbrisiRecept(id) ResponseEntity
    }

    class Uporabnik {
        <<entiteta>>
        -long id
        -String uporabniskoIme
        -String geslo
        -String vloga
    }

    class UporabnikRepository {
        <<vmesnik>>
        +findByUporabniskoIme(uporabniskoIme) Uporabnik
        +existsByUporabniskoIme(uporabniskoIme) boolean
    }

    class PrijavaStoritev {
        <<storitev>>
        -Map seje
        +ustvariSejo(uporabniskoIme) String
        +koncajSejo(glava) void
        +najdiPrijavljenega(glava) Uporabnik
    }

    class PrijavaNadzorna {
        <<kontroler /api/auth>>
        -BCryptPasswordEncoder kodirnik
        +registracija(zahteva) ResponseEntity
        +prijava(zahteva) ResponseEntity
        +odjava(glava) ResponseEntity
        +jaz(glava) ResponseEntity
    }

    class PrijavaZahteva {
        <<record>>
        String uporabniskoIme
        String geslo
    }

    class PrijavaOdgovor {
        <<record>>
        String zeton
        String uporabniskoIme
        String vloga
    }

    class ZacetniPodatki {
        <<CommandLineRunner>>
        -String adminGeslo
        +run(args) void
    }

    class App {
        <<React komponenta>>
        +fetchRecipes() void
        +handleSubmit(e) void
        +handleEdit(recept) void
        +handleDelete(id) void
        +handleLike(recept) void
        +handleOpen(id) void
        +handleAvtSubmit(e) void
        +handleOdjava() void
    }

    ReceptiNadzorna ..> ReceptiRepository : uporablja
    ReceptiNadzorna ..> Recepti : upravlja
    ReceptiNadzorna ..> PrijavaStoritev : preveri prijavo
    ReceptiRepository ..> Recepti : shranjuje

    PrijavaNadzorna ..> UporabnikRepository : uporablja
    PrijavaNadzorna ..> PrijavaStoritev : uporablja
    PrijavaNadzorna ..> PrijavaZahteva : sprejme
    PrijavaNadzorna ..> PrijavaOdgovor : vrne
    PrijavaNadzorna ..> Uporabnik : ustvari
    PrijavaStoritev ..> UporabnikRepository : uporablja
    PrijavaStoritev ..> Uporabnik : vrne
    UporabnikRepository ..> Uporabnik : shranjuje
    ZacetniPodatki ..> UporabnikRepository : uporablja
    ZacetniPodatki ..> Uporabnik : ustvari administratorja

    BackendApplication ..> ZacetniPodatki : zažene ob zagonu
    App ..> ReceptiNadzorna : kliče REST API
    App ..> PrijavaNadzorna : kliče REST API
```

**Vloga in namen razredov**

- `BackendApplication` je vstopna točka, ki zažene Spring Boot.
- `Recepti` je osrednji podatkovni razred (tabela `recepti`). Hrani vsebino recepta, osnovno število porcij, kategorijo in število všečkov.
- `ReceptiRepository` bere in shranjuje recepte v podatkovno bazo ter izvaja poizvedbe za iskanje po imenu in sestavinah, za filtriranje po kategoriji in za lestvico najbolj všečkanih receptov.
- `ReceptiNadzorna` sprejema REST zahteve za branje, iskanje, filtriranje, paginacijo, CRUD in spreminjanje števila všečkov. Dodajanje recepta zahteva prijavo, sicer vrne 401. Pri dodajanju in urejanju preveri tudi število porcij; neveljavne vrednosti zavrne s statusom 400.
- `Uporabnik` je entiteta uporabniškega računa (tabela `uporabnik`). Geslo je shranjeno zgoščeno (BCrypt), vloga je `UPORABNIK` ali `ADMINISTRATOR`.
- `UporabnikRepository` bere in shranjuje uporabnike v bazo.
- `PrijavaStoritev` ustvarja in hrani seje (žetone v pomnilniku) ter iz glave `Authorization` poišče prijavljenega uporabnika. Uporabljajo jo kontrolerji, ki preverjajo prijavo ali vlogo.
- `PrijavaNadzorna` sprejema REST zahteve za registracijo, prijavo, odjavo in podatke o prijavljenem uporabniku.
- `PrijavaZahteva` in `PrijavaOdgovor` sta zapisa (`record`) s podatki, ki jih obličje pošlje in prejme pri prijavi in registraciji.
- `ZacetniPodatki` ob zagonu ustvari administratorja `admin`, če je nastavljena okoljska spremenljivka `ADMIN_GESLO`.
- `App` je Reactov uporabniški vmesnik. Pridobi recepte, kategorije in lestvico Top 10, izvaja prijavo, registracijo in odjavo, žeton shrani v `localStorage` ter pošilja spremembe zaledju.

**Ključne metode**

`najdiPrijavljenega` iz glave `Authorization: Bearer <žeton>` vrne uporabnika ali `null`. `dodajRecept` na tej podlagi zavrne goste s statusom 401. `pridobiStran` uporabi iskalni niz, kategorijo in podatke o strani ter vrne ustrezne recepte. `pridobiTopVseckane` vrne največ 10 receptov z vsaj enim všečkom (poizvedba `najdiNajboljVseckane`), urejenih po številu všečkov, pri izenačenju po imenu. `posodobiRecept` in `izbrisiRecept` izvajata osnovne spremembe receptov. `dodajVseck` in `odstraniVseck` posodobita števec všečkov. `registracija` preveri vnos in uporabniško ime ter shrani uporabnika z zgoščenim geslom, `prijava` primerja geslo in vrne žeton.

---

## 1. O projektu

Aplikacija uporabniku omogoča, da na enem mestu hrani svoje recepte. Zaledje (backend) in obličje (frontend) sta ločena projekta v ločenih mapah, ki komunicirata prek REST API-ja.

**Cilji projekta**
- vzpostaviti delujočo spletno aplikacijo z ločenim zaledjem in obličjem,
- podatke trajno shranjevati v podatkovni bazi PostgreSQL,
- API dokumentirati s Swaggerjem (OpenAPI).

**Funkcionalnosti**
- dodajanje, pregledovanje (vseh in enega recepta), posodabljanje in brisanje receptov (CRUD),
- iskanje receptov po imenu ali sestavinah (ne razlikuje velikih in malih črk),
- izbira kategorije recepta iz fiksnega seznama (predjed, glavna jed, priloga, juha, sladica, pijača); recept brez izbire dobi kategorijo »Brez kategorije«,
- filtriranje receptov po kategoriji, tudi skupaj z iskanjem,
- registracija, prijava in odjava uporabnikov (gesla so shranjena zgoščena z BCrypt, prijava poteka z žetonom),
- všečkanje receptov (števec všečkov; obličje si zapomni všečkane recepte v brskalniku),
- lestvica Top 10 najbolj všečkanih receptov na vrhu strani (recepti z vsaj enim všečkom; klik odpre celoten recept),
- prilagajanje prikazanih količin sestavin izbranemu številu porcij; izvirne količine recepta ostanejo shranjene,
- paginacija seznama (obličje zahteva 3 recepte na stran, najnovejši so zgoraj).

### Podatkovni model
Tabela `recepti` (ustvari se samodejno ob prvem zagonu zaledja):

| Stolpec        | Tip                       | Opis                                  |
|----------------|---------------------------|---------------------------------------|
| `id`           | `bigint` (primarni ključ) | unikatni identifikator, ga dodeli baza |
| `ime`          | `varchar(255)`            | naziv jedi                            |
| `opis`         | `varchar(255)`            | kratek povzetek jedi                  |
| `sestavine`    | `varchar(2000)`           | seznam sestavin s količinami          |
| `navodila`     | `varchar(5000)`           | postopek priprave                     |
| `cas_priprave` | `integer`                 | čas priprave v minutah                |
| `porcije`      | `integer`                 | osnovno število porcij; novi recepti privzeto 4, stare vrednosti brez podatka API obravnava kot 4 |
| `kategorija`   | `varchar(255)`            | kategorija recepta                    |
| `vseckov`      | `integer`                 | število všečkov recepta (privzeto 0)  |



### Tabela `uporabnik`
Uporabniški računi (ustvari se samodejno ob zagonu zaledja):

| Stolpec            | Tip                       | Opis                                                    |
|--------------------|---------------------------|---------------------------------------------------------|
| `id`               | `bigint` (primarni ključ) | unikatni identifikator, ga dodeli baza                  |
| `uporabnisko_ime`  | `varchar(30)` (unikatno)  | uporabniško ime (shranjeno z malimi črkami)             |
| `geslo`            | `varchar(100)`            | zgoščeno geslo (BCrypt), gesla v čistopisu ni nikjer    |
| `vloga`            | `varchar(20)`             | `UPORABNIK` ali `ADMINISTRATOR`                         |

### REST API
Prijava in registracija imata osnovni naslov `http://localhost:8080/api/auth`:

| Metoda | Pot                        | Opis                                                                  | Odgovor                |
|--------|----------------------------|-----------------------------------------------------------------------|------------------------|
| `POST` | `/api/auth/registracija`   | ustvari račun (`uporabniskoIme` 3 do 30 znakov, `geslo` vsaj 6 znakov) | 200 / 400 / 409        |
| `POST` | `/api/auth/prijava`        | prijavi uporabnika in vrne žeton                                      | 200 / 401              |
| `POST` | `/api/auth/odjava`         | konča sejo (žeton v glavi `Authorization: Bearer <žeton>`)            | 204                    |
| `GET`  | `/api/auth/jaz`            | vrne prijavljenega uporabnika                                         | 200 / 401              |

Recepti imajo osnovni naslov `http://localhost:8080/api/recepti`:: `http://localhost:8080/api/recepti`

| Metoda   | Pot                     | Opis                                                                                         | Odgovor                |
|----------|-------------------------|----------------------------------------------------------------------------------------------|------------------------|
| `GET`    | `/api/recepti`          | vrne vse recepte                                                                             | 200                    |
| `GET`    | `/api/recepti/stran`    | vrne eno stran receptov, z iskanjem (`iskanje`), filtrom kategorije (`kategorija`) in paginacijo (`stran`, `velikost`; privzeta velikost je 3) | 200 |
| `GET`    | `/api/recepti/kategorije` | vrne fiksen seznam kategorij receptov                                                     | 200 |
| `GET`    | `/api/recepti/top-vseckani` | vrne največ 10 receptov z vsaj enim všečkom, od najbolj všečkanega                       | 200                    |
| `GET`    | `/api/recepti/{id}`     | vrne en recept                                                                               | 200 / 404              |
| `POST`   | `/api/recepti`          | doda nov recept (samo prijavljen uporabnik, glava `Authorization`)                                                                              | 200 / 400 / 401                    |
| `PUT`    | `/api/recepti/{id}`     | posodobi obstoječi recept                                                                    | 200 / 400 / 404              |
| `POST`   | `/api/recepti/{id}/vseck` | poveča število všečkov recepta za 1                                                        | 200 / 404              |
| `DELETE` | `/api/recepti/{id}/vseck` | zmanjša število všečkov recepta za 1 (ne pod 0)                                            | 200 / 404              |
| `DELETE` | `/api/recepti/{id}`     | izbriše recept                                                                               | 204 / 404              |

Telo zahtev `POST /api/recepti` in `PUT /api/recepti/{id}` sprejme tudi polje `porcije` (pozitivno celo število). Pri neveljavnem številu porcij API vrne HTTP 400. Odgovori z receptom vsebujejo osnovno število porcij.

Interaktivna dokumentacija (Swagger UI) je na `http://localhost:8080/swagger-ui/index.html`.

---

## 2. Uporabljene tehnologije
### Zaledje (`backend/`)

| Tehnologija               | Verzija | Namen                                   |
|---------------------------|---------|-----------------------------------------|
| Java (JDK)                | 21      | programski jezik                        |
| Spring Boot               | 3.2.5   | ogrodje za zaledje                      |
| Spring Web                | (v Spring Boot 3.2.5) | REST API                  |
| Spring Data JPA (Hibernate) | (v Spring Boot 3.2.5) | delo z bazo                |
| PostgreSQL JDBC gonilnik  | (upravlja Spring Boot) | povezava z bazo           |
| springdoc-openapi (Swagger UI) | 2.5.0 | dokumentacija API-ja                |
| Maven (Maven Wrapper `mvnw`) | priložen projektu | gradnja projekta in odvisnosti |

### Obličje (`frontend/`)

| Tehnologija | Verzija | Namen                                  |
|-------------|---------|----------------------------------------|
| React       | 19.3.1  | knjižnica za uporabniški vmesnik       |
| Vite        | 8.3.4   | razvojni strežnik in gradnja           |
| Axios       | 1.20.0  | HTTP zahteve na zaledje                |
| Node.js     | 24.13.0 | izvajalno okolje                       |

### Podatkovna baza
| Tehnologija | Verzija | Namen                |
|-------------|---------|----------------------|
| PostgreSQL  | 18      | podatkovna baza `recepti` |

---

## 3. Struktura projekta
```
recepti-app/
├── README.md
├── .gitignore
├── docs/                                 # diagram in dokumentacija
│   ├── DPU.png                           # diagram primerov uporabe
│   ├── planningpoker1.png                # posnetek glasovanja US-08-T1
│   ├── planningpoker2.png                # posnetek glasovanja US-08-T2
│   ├── planningpoker3.png                # posnetek glasovanja US-08-T3
│   ├── PrimeriUporabe.md                 # podrobni opisi primerov uporabe
│   ├── user-stories.md                   # uporabniške zgodbe in sprejemni kriteriji (Vaja 6)
│   ├── user-stories_v2.md                # uporabniške zgodbe in sprejemni kriteriji (Vaja 8)
│   └── scrum_v1.md                       # Scrum načrt in EPIC ocena za US-08 (Vaja 10)
├── postman/                              # zbirka zahtev za Postman
├── testiranje/                           # poročilo o testiranju (unit testi)
│   └── porocilo_testiranja.md
├── backend/                              # zaledje (Spring Boot, Maven)
│   ├── .gitattributes
│   ├── .gitignore
│   ├── .mvn/                             # nastavitve Maven Wrapperja
│   ├── mvnw                              # Maven Wrapper (Linux / macOS)
│   ├── mvnw.cmd                          # Maven Wrapper (Windows)
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/recepti/
│       │   │   ├── BackendApplication.java
│       │   │   ├── Recepti.java
│       │   │   ├── ReceptiRepository.java
│       │   │   ├── ReceptiNadzorna.java
│       │   │   ├── Uporabnik.java
│       │   │   ├── UporabnikRepository.java
│       │   │   ├── PrijavaStoritev.java
│       │   │   ├── PrijavaNadzorna.java
│       │   │   ├── PrijavaZahteva.java
│       │   │   ├── PrijavaOdgovor.java
│       │   │   └── ZacetniPodatki.java
│       │   └── resources/
│       │       └── application.properties
│       └── test/java/recepti/
│           ├── BackendApplicationTests.java
│           ├── BrisanjeReceptaTest.java
│           ├── FiltriranjeReceptovTest.java
│           ├── KomentarNadzornaTest.java
│           ├── LestvicaVseckanihReceptovTest.java
│           ├── PorcijeReceptovTest.java
│           ├── PrijavaNadzornaTest.java
│           └── PrijavaStoritevTest.java
└── frontend/                             # obličje (React + Vite)
    ├── .gitignore
    ├── public/                           # statične datoteke
    ├── index.html
    ├── package.json
    ├── package-lock.json
    ├── vite.config.js
    ├── eslint.config.js
    └── src/
        ├── App.css
        ├── App.jsx
        ├── assets/
        │   ├── hero.png
        │   ├── react.svg
        │   └── vite.svg
        ├── index.css
        └── main.jsx
```

### Zaledje
| Datoteka                  | Vsebina                                                                 |
|---------------------------|-------------------------------------------------------------------------|
| `BackendApplication.java` | vstopna točka, zažene Spring Boot                                       |
| `Recepti.java`            | entiteta, ki predstavlja tabelo `recepti`                               |
| `ReceptiRepository.java`  | vmesnik za delo z bazo (CRUD, iskanje po straneh, iskanje znotraj kategorije)                     |
| `ReceptiNadzorna.java`    | kontroler z REST end pointi in opisi za Swagger                         |
| `Uporabnik.java`, `UporabnikRepository.java` | entiteta in vmesnik za uporabniške račune              |
| `PrijavaStoritev.java`    | hrani prijavljene uporabnike (žetoni); druge kontrolerje oskrbi z metodo `najdiPrijavljenega` |
| `PrijavaNadzorna.java`    | kontroler za registracijo, prijavo, odjavo in prijavljenega uporabnika  |
| `PrijavaZahteva.java`, `PrijavaOdgovor.java` | podatki, ki jih obličje pošlje in dobi pri prijavi |
| `ZacetniPodatki.java`     | ob zagonu ustvari administratorja, če je nastavljena `ADMIN_GESLO`      |
| `application.properties`  | nastavitve aplikacije in povezave z bazo (vrednosti iz okoljskih spremenljivk) |
| `pom.xml`                 | odvisnosti in nastavitve gradnje                                        |
| `mvnw`, `mvnw.cmd`, `.mvn/` | Maven Wrapper: omogoča gradnjo in zagon brez nameščenega Mavena       |

### Obličje
| Datoteka               | Vsebina                                                                       |
|------------------------|-------------------------------------------------------------------------------|
| `index.html`           | osnovna stran z elementom `root`                                              |
| `src/main.jsx`         | vstopna točka, izriše komponento `App`                                        |
| `src/App.jsx`          | vsa logika in uporabniški vmesnik (obrazec, seznam, iskanje, kategorije, všečki, lestvica Top 10, prijava, okno z receptom, paginacija, klici na zaledje) |
| `src/App.css`          | stili aplikacije                                                              |
| `src/index.css`        | globalni stili (trenutno prazna)                                              |
| `public/`              | statične datoteke, ki se prenesejo brez obdelave                              |
| `package.json`         | odvisnosti in ukazi (`npm run dev`, `npm run build`)                          |
| `package-lock.json`    | natančne verzije nameščenih knjižnic                                          |
| `vite.config.js`       | nastavitve razvojnega strežnika Vite                                          |
| `eslint.config.js`     | pravila za preverjanje kode (ESLint)                                          |

### Ostalo

| Mapa / datoteka | Vsebina                                                  |
|-----------------|----------------------------------------------------------|
| `postman/`      | zbirka zahtev za preizkušanje API-ja v Postmanu          |
| `docs/`         | diagram primerov uporabe, opisi primerov uporabe in uporabniške zgodbe |
| `testiranje/`   | poročilo o testiranju ([porocilo_testiranja.md](testiranje/porocilo_testiranja.md)); sami unit testi so v `backend/src/test/java/recepti/` |
| `.gitignore`    | datoteke in mape, ki se ne shranjujejo v repozitorij (ločena datoteka v korenu, v `backend/` in v `frontend/`, vsaka velja za svojo mapo) |

---

## 4. Navodila za nameščanje in zagon

### 4.1 Predpogoji

Pred zagonom morajo biti nameščeni:

- [Git](https://git-scm.com/)
- [JDK 21](https://adoptium.net/)
- [Node.js](https://nodejs.org/) 20.19+ ali 22.12+ (razvito z 24.13.0) in `npm`
- [PostgreSQL](https://www.postgresql.org/download/) (zagnan na vratih `5432`)

Maven ni potreben, ker projekt vsebuje Maven Wrapper (`mvnw`).

Preveri namestitev:

```bash
java -version
node -v
npm -v
```

Verzijo PostgreSQL preveri v pgAdminu (poizvedba `SELECT version();`). Ukaz `psql --version` deluje, če je mapa `bin` v namestitvi PostgreSQL dodana v sistemsko pot `PATH`.

### 4.2 Kloniranje repozitorija

```bash
git clone https://github.com/svensmiljanic-um/recepti-app.git
cd recepti-app
```

### 4.3 Priprava podatkovne baze

Ustvari prazno bazo `recepti` (v pgAdminu ali v `psql`):

```sql
CREATE DATABASE recepti;
```

Uporabnik `postgres` ima geslo, ki je bilo nastavljeno ob namestitvi PostgreSQL. To geslo uporabi kot `DB_PASSWORD` (korak 4.4).

Tabele ni treba ustvariti ročno. Ob prvem zagonu jo ustvari Spring (`spring.jpa.hibernate.ddl-auto=update`).

### 4.4 Okoljske spremenljivke (zaledje)
Podatki za povezavo z bazo se berejo iz okoljskih spremenljivk, zato v repozitoriju ni gesel.

| Spremenljivka | Obvezna | Privzeta vrednost                          | Opis                          |
|---------------|---------|--------------------------------------------|-------------------------------|
| `DB_URL`      | ne      | `jdbc:postgresql://localhost:5432/recepti` | naslov baze                   |
| `DB_USERNAME` | ne      | `postgres`                                 | uporabnik baze                |
| `DB_PASSWORD` | **da**  | (ni privzete vrednosti)                    | geslo uporabnika baze         |
| `ADMIN_GESLO` | ne      | (ni privzete vrednosti)                    | če je nastavljena, se ob zagonu ustvari administrator z uporabniškim imenom `admin` in tem geslom |

Nastavitev:

```bash
# Linux / macOS
export DB_PASSWORD='tvoje_geslo'

# Windows (PowerShell)
$env:DB_PASSWORD = "tvoje_geslo"
```

Spremenljivka velja samo v terminalu, v katerem je nastavljena, zato v istem terminalu zaženi tudi zaledje.

V IntelliJ IDEA: **Run → Edit Configurations → BackendApplication → Environment variables** in vpiši `DB_PASSWORD=tvoje_geslo`.

### 4.5 Zagon zaledja

```bash
cd backend

# Linux / macOS
./mvnw spring-boot:run

# Windows (PowerShell in ukazni poziv)
.\mvnw.cmd spring-boot:run
```

Zaledje se zažene na `http://localhost:8080`. Ob prvem zagonu Maven Wrapper prenese potrebne knjižnice, zato je potrebna internetna povezava.

### 4.6 Zagon obličja

V novem terminalu:

```bash
cd frontend
npm install
npm run dev
```

Obličje se zažene na `http://localhost:5173`. Naslov zaledja je določen v konstanti `API_URL` v `src/App.jsx`.

### 4.7 Preverjanje

| Kaj                | Naslov                                          |
|--------------------|-------------------------------------------------|
| Aplikacija         | http://localhost:5173                           |
| Swagger UI         | http://localhost:8080/swagger-ui/index.html     |
| API (vsi recepti)  | http://localhost:8080/api/recepti               |

### 4.8 Pogoste težave

| Težava | Rešitev |
|--------|---------|
| `Could not resolve placeholder 'DB_PASSWORD'` | nastavi okoljsko spremenljivko `DB_PASSWORD` (korak 4.4) |
| `password authentication failed` | geslo v `DB_PASSWORD` se ne ujema z geslom uporabnika v PostgreSQL |
| `Connection refused` / `database "recepti" does not exist` | zaženi PostgreSQL in ustvari bazo `recepti` (korak 4.3) |
| `Port 8080 was already in use` | zapri program, ki uporablja vrata 8080, ali spremeni `server.port` |
| V brskalniku napaka CORS | obličje mora teči na `http://localhost:5173` (tako je nastavljen `@CrossOrigin` v zaledju) |
| `Permission denied` pri `./mvnw` (Linux / macOS) | zaženi `chmod +x mvnw` ali `sh mvnw spring-boot:run` |
| `mvnw.cmd is not recognized` (PowerShell) | uporabi `.\mvnw.cmd spring-boot:run` (s piko in poševnico na začetku) |

---

## 5. Navodila za razvijalce
### 5.1 Delo z repozitorijem

- Veja `main` vsebuje delujočo različico. Nanjo se ne piše neposredno.
- Vsako delo poteka na svoji veji, ki se po končanem delu združi v `main` s pull requestom.

```bash
# 1. posodobi main
git checkout main
git pull

# 2. ustvari novo vejo
git checkout -b feature/razvrscanje-receptov

# 3. delaj, nato spremembe shrani
git add .
git commit -m "feat: dodaj razvrščanje receptov"

# 4. objavi vejo
git push -u origin feature/razvrscanje-receptov
```

Na GitHubu nato odpri **Pull request** v vejo `main`, preveri spremembe (zavihek *Files changed*), ga združi (*Merge*) in izbriši vejo.

### 5.2 Poimenovanje vej

| Predpona      | Uporaba                      | Primer                          |
|---------------|------------------------------|---------------------------------|
| `feature/`    | nova funkcionalnost          | `feature/iskanje-receptov`      |
| `fix/`        | popravek napake              | `fix/napaka-pri-brisanju`       |
| `docs/`       | dokumentacija                | `docs/posodobitev-readme`       |
| `refactor/`   | preurejanje kode brez novih funkcij | `refactor/kontroler`      |

### 5.3 Sporočila commitov

Format: `tip: kratek opis v povedni obliki`

| Tip         | Pomen                                  | Primer                               |
|-------------|----------------------------------------|--------------------------------------|
| `feat`      | nova funkcionalnost                    | `feat: dodaj paginacijo`             |
| `fix`       | popravek napake                        | `fix: popravi osveževanje seznama`   |
| `docs`      | dokumentacija                          | `docs: dopolni navodila za zagon`    |
| `style`     | oblika kode brez spremembe delovanja   | `style: uredi zamike`                |
| `refactor`  | preurejanje kode                       | `refactor: poenoti imena parametrov` |

### 5.4 Pred pull requestom
- zaledje in obličje se zaženeta brez napak,
- vse CRUD operacije delujejo (preveri v aplikaciji ali v Swaggerju),
- novi end pointi imajo `@Operation` opis za Swagger,
- v repozitorij niso dodani gesla, mapi `node_modules/` in `target/` ter nastavitve urejevalnika (to ureja `.gitignore`).

Pred pull requestom zaženi tudi teste (`./mvnw test`, glej poglavje [Testiranje](#7-testiranje)). Test `BackendApplicationTests` preveri zagon aplikacije in zahteva delujočo bazo ter nastavljen `DB_PASSWORD`; unit testi tega ne potrebujejo.

### 5.5 Dodajanje nove funkcionalnosti
1. **Zaledje:** po potrebi razširi entiteto `Recepti`, dodaj metodo v `ReceptiRepository`, nov end point v `ReceptiNadzorna` in opis z `@Operation`.
2. **Obličje:** dodaj stanje in klic z Axiosom v `App.jsx` ter stile v `App.css`.
3. **Dokumentacija:** posodobi tabelo REST API in seznam funkcionalnosti v tem README.

---

## 6. Standardi kodiranja

### Java (zaledje)

- Razredi: `PascalCase` (`ReceptiNadzorna`), metode in spremenljivke: `camelCase` (`pridobiVseRecepte`), paketi: male črke (`recepti`), konstante: `VELIKE_CRKE`.
- Zamik: 4 presledki.
- Kontroler vrača ustrezne HTTP statuse (200, 204, 404).
- Polje `cas_priprave` ohranja ime iz podatkovnega modela, ker je enako ime uporabljeno tudi v bazi in v JSON-u. Za nova polja se uporablja `camelCase`.

### React (obličje)

- Komponente: `PascalCase` (`App`), spremenljivke in funkcije: `camelCase`, funkcije za dogodke se začnejo s `handle` (`handleSubmit`).
- Zamik: 4 presledki v `App.jsx`.
- Za stanje se uporablja `useState`, za branje podatkov ob spremembi `useEffect`.
- Naslov API-ja je v konstanti `API_URL`, ne na več mestih.
- Napake pri klicih se ujamejo s `try/catch`.

### CSS

- Imena razredov: male črke z vezaji (`recipe-card`, `btn-primary`).
- Stili so razdeljeni po razdelkih z kratkimi komentarji.

### REST API

- Poti so v množini in z malimi črkami (`/api/recepti`).
- Metode: `GET` (branje), `POST` (dodajanje), `PUT` (posodabljanje), `DELETE` (brisanje).
- Vsak end point ima `@Operation` opis za Swagger.

### Komentarji in imena

- Komentarji so v slovenščini in razložijo, zakaj ali kaj koda počne.
- Imena datotek in razredov so jasna in opisna.
- Gesel ali drugih skrivnosti se ne vpisuje v kodo, uporabijo se okoljske spremenljivke.

---

## 7. Testiranje

Zaledje ima unit teste (JUnit 5 in Mockito, vključena v `spring-boot-starter-test`). Teste smo dodali v Vaji 8.

- **Testi:** `backend/src/test/java/recepti/`. Poimenovani so po razredu, ki ga testirajo (`PrijavaNadzornaTest`, `PrijavaStoritevTest`, `KomentarNadzornaTest`, `BrisanjeReceptaTest`, `PorcijeReceptovTest`, ...).
- **Poročilo o testiranju:** mapa [`testiranje/`](testiranje/porocilo_testiranja.md) z opisom testov, odgovornostmi članov in analizo uspešnosti.
- **Zagon:**

```bash
cd backend
./mvnw test                                  # vsi testi
./mvnw test -Dtest=PrijavaNadzornaTest       # samo en testni razred
```

Unit testi kličejo kontrolerje in storitve neposredno, bazo pa nadomestijo z lažnim repozitorijem (`@Mock`), zato ne potrebujejo PostgreSQL in `DB_PASSWORD`.
