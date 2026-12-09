# Poročilo o testiranju (Vaja 8: Unit testi)
## Člani skupine in odgovornosti

| Član             | Testirana funkcionalnost                          | Testni razredi                                   | Število testov |
|------------------|---------------------------------------------------|--------------------------------------------------|----------------|
| Sven Smiljanić   | Registracija, prijava in odjava (US-04)           | `PrijavaNadzornaTest`, `PrijavaStoritevTest`     | 21             |
| Žak Lipič        | Filtriranje po kategoriji (US-02) in lestvica najbolj všečkanih receptov (US-05) | `FiltriranjeReceptovTest`, `LestvicaVseckanihReceptovTest` | 4 |
| Luka Orešnik     |                       |                     |         |

Testi so v mapi `backend/src/test/java/recepti/`, to poročilo pa je v mapi `testiranje/`.

## Uporabljena orodja

- **JUnit 5** (`@Test`, `@BeforeEach`, `@DisplayName`, `@ParameterizedTest` z `@ValueSource`),
- **Mockito** (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `ArgumentCaptor`, `verify`),
- oboje je že vključeno v `spring-boot-starter-test`.

Testi so pravi unit testi: kontrolerje in storitve kličemo neposredno kot navadne Java razrede, bazo pa nadomestimo z lažnim (`@Mock`) `UporabnikRepository`. Zato ne potrebujejo zagnanega Springa, PostgreSQL ali nastavljenega `DB_PASSWORD`.

## Zagon testov

```bash
cd backend
./mvnw test                                    # vsi testi
./mvnw test -Dtest=PrijavaNadzornaTest         # samo en razred
```

Privzeti test `BackendApplicationTests` zahteva delujočo bazo in `DB_PASSWORD`, naši unit testi pa ne.

## Testi: Sven Smiljanić (registracija, prijava, odjava)

Prijava je varnostno pomembna: napaka tu pomeni, da bi lahko nepooblaščena oseba dodajala recepte ali da bi bila gesla slabo zaščitena. Zato testi pokrivajo uspešne in neuspešne scenarije.

### `PrijavaNadzornaTest` (14 testov)

| Test | Kaj preverja | Zakaj je pomemben |
|------|--------------|-------------------|
| `registracija_veljavenVnos_shraniUporabnika` | ime se shrani z malimi črkami in brez presledkov, vloga je `UPORABNIK`, geslo je shranjeno zgoščeno (BCrypt) in ustreza vpisanemu | geslo ne sme biti v čistopisu, nihče se ne sme sam registrirati kot administrator |
| `registracija_zasedenoIme_vrne409` | zasedeno ime vrne 409 in uporabnika ne shrani | preprečuje podvojene račune |
| `registracija_prekratkoGeslo_vrne400` (parametriziran: `""`, `abc`, `12345`) | prekratko geslo vrne 400 | pravila za geslo |
| `registracija_predolgoGeslo_vrne400` | geslo z 73 znaki vrne 400 s pravilnim sporočilom | BCrypt upošteva samo 72 znakov |
| `registracija_manjkajocGeslo_vrne400` | geslo `null` vrne 400 | zahteva brez gesla ne sme sprožiti napake |
| `registracija_manjkajoceIme_vrne400` | ime `null` vrne 400 | zahteva brez imena ne sme sprožiti napake |
| `registracija_neveljavnoIme_vrne400` (parametriziran: prazno, kratko, presledek, šumnik, `@`, predolgo) | neveljavno ime vrne 400 in uporabnika ne shrani | omejitev znakov in dolžine |
| `prijava_pravilniPodatki_vrneZeton` | prijava vrne žeton, ime in vlogo; žeton deluje v `PrijavaStoritev` | osnovni uspešen tok |
| `prijava_napacnoGeslo_vrne401` | napačno geslo vrne 401 | negativni scenarij |
| `prijava_neobstojecUporabnik_vrne401` | neobstoječ uporabnik dobi enako sporočilo kot napačno geslo | ne razkrijemo, kateri uporabniki obstajajo |
| `prijava_administrator_vrneVlogoAdministrator` | administrator dobi vlogo `ADMINISTRATOR` | vloga je podlaga za US-06 |
| `odjava_veljavenZeton_koncaSejo` | po odjavi vrne 204 in žeton ne velja več | seja se res konča |
| `jaz_prijavljen_vrne200` | `GET /jaz` vrne ime in vlogo | frontend po osvežitvi strani |
| `jaz_gost_vrne401` | brez žetona vrne 401 | gost ni prijavljen |

### `PrijavaStoritevTest` (7 testov)

| Test | Kaj preverja |
|------|--------------|
| `ustvariSejo_veljavenZeton_najdeUporabnika` | ustvarjen žeton najde prijavljenega uporabnika |
| `ustvariSejo_dveSeji_razlicnaZetona` | vsaka seja dobi drug žeton |
| `koncajSejo_zetonNeVeljaVec` | po koncu seje žeton ne velja |
| `najdiPrijavljenega_neznanZeton_vrneNull` | neznan žeton ne vrne uporabnika |
| `najdiPrijavljenega_napacnaGlava_vrneNull` | `null`, prazna glava, brez `Bearer ` in `Basic` ne vrnejo uporabnika |
| `koncajSejo_neveljavnaGlava_neSprozNapake` | odjava z neveljavno glavo ne sproži izjeme |
| `koncajSejo_druga_sejaOstane` | odjava ene seje ne vpliva na drugo |

## Testi: Žak Lipič (US-02 in US-05)

Testi kličejo metodi `pridobiStran` in `pridobiTopVseckane` neposredno. Repozitoriji so Mockito ponaredki, zato se preverja izbira poizvedbe, posredovani parametri in vrnjeni rezultat brez zagona podatkovne baze.

### `FiltriranjeReceptovTest` (2 testa, US-02)

| Test | Kaj preverja | Zakaj je pomemben |
|------|--------------|-------------------|
| `pridobiStran_izbranaKategorija_kliceKategoricnoPoizvedbo` | Za izbrano kategorijo in iskalni niz pokliče kategorično poizvedbo, uporabi pravilno številko strani in velikost ter vrne rezultat | Preveri filtriranje po kategoriji, iskanje in paginacijo skupaj |
| `pridobiStran_brezKategorije_kliceSplosnoIskanje` | Brez izbrane kategorije uporabi splošno iskanje po imenu ali sestavinah | Preveri obnašanje pri praznem filtru kategorije |

### `LestvicaVseckanihReceptovTest` (2 testa, US-05)

| Test | Kaj preverja | Zakaj je pomemben |
|------|--------------|-------------------|
| `pridobiTopVseckane_vracaRezultateInZahtevaDesetReceptov` | Vrne rezultat repozitorija in zahteva prvo stran z največ 10 recepti | Preveri omejitev lestvice Top 10 |
| `pridobiTopVseckane_brezRezultatov_vrnePrazenSeznam` | Ob praznem rezultatu repozitorija vrne prazen seznam | Preveri primer, ko še ni všečkanih receptov |

## Testi: Luka Orešnik


## Analiza uspešnosti

**Rezultat zagona:** `[vpiši po zagonu ./mvnw test]` — rezultat je treba dopisati po dejanskem zagonu vseh testov.

**Odkrita napaka (Sven):** pri pripravi testa `registracija_predolgoGeslo_vrne400` je bilo ugotovljeno, da je `PrijavaNadzorna.registracija` za geslo z več kot 72 znaki vračala sporočilo »Geslo mora imeti vsaj 6 znakov.«, kar uporabniku ne pove, kaj je narobe. Pogoj za prekratko in predolgo geslo je bil združen v eno vejo z enim sporočilom.

**Popravek:** pogoj je razdeljen na dva dela. Prekratko geslo (pod 6 znakov) še vedno vrne »Geslo mora imeti vsaj 6 znakov.«, predolgo geslo (nad 72 znakov) pa vrne »Geslo ne sme imeti več kot 72 znakov.«. Test preverja novo sporočilo.

**Ostali testi:**
