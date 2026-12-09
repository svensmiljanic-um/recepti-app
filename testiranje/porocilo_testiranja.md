# Poročilo o testiranju (Vaja 8: Unit testi)
## Člani skupine in odgovornosti

| Član             | Testirana funkcionalnost                          | Testni razredi                                   | Število testov |
|------------------|---------------------------------------------------|--------------------------------------------------|----------------|
| Sven Smiljanić   | Registracija, prijava in odjava (US-04)           | `PrijavaNadzornaTest`, `PrijavaStoritevTest`     | 10             |
| Žak Lipič        | Filtriranje po kategoriji (US-02) in lestvica najbolj všečkanih receptov (US-05) | `FiltriranjeReceptovTest`, `LestvicaVseckanihReceptovTest` | 4              |
| Luka Orešnik     |                       |                     |                |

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

Prijava je varnostno pomembna: napaka tu pomeni, da bi lahko nepooblaščena oseba dodajala recepte ali da bi bila gesla slabo zaščitena. Izbrali smo najpomembnejše uspešne in neuspešne scenarije.

### `PrijavaNadzornaTest` (7 testov)

| Test | Kaj preverja | Zakaj je pomemben |
|------|--------------|-------------------|
| `registracija_veljavenVnos_shraniUporabnika` | ime se shrani z malimi črkami in brez presledkov, vloga je `UPORABNIK`, geslo je shranjeno zgoščeno (BCrypt) in ustreza vpisanemu | geslo ne sme biti v čistopisu, nihče se ne sme sam registrirati kot administrator |
| `registracija_zasedenoIme_vrne409` | zasedeno ime vrne 409 in uporabnika ne shrani | preprečuje podvojene račune |
| `registracija_prekratkoGeslo_vrne400` (parametriziran: `""`, `abc`, `12345`) | prekratko geslo vrne 400 | pravila za geslo |
| `registracija_predolgoGeslo_vrne400` | geslo z 73 znaki vrne 400 s pravilnim sporočilom | BCrypt upošteva samo 72 znakov (test je odkril napako, glej spodaj) |
| `prijava_pravilniPodatki_vrneZeton` | prijava vrne žeton, ime in vlogo; žeton deluje v `PrijavaStoritev` | osnovni uspešen tok |
| `prijava_napacnoGeslo_vrne401` | napačno geslo vrne 401 | negativni scenarij prijave |
| `jaz_gost_vrne401` | brez žetona `GET /jaz` vrne 401 | gost ni prijavljen |

### `PrijavaStoritevTest` (3 testi)

| Test | Kaj preverja |
|------|--------------|
| `ustvariSejo_veljavenZeton_najdeUporabnika` | ustvarjen žeton najde prijavljenega uporabnika |
| `koncajSejo_zetonNeVeljaVec` | po koncu seje (odjavi) žeton ne velja več |
| `najdiPrijavljenega_napacnaGlava_vrneNull` | `null`, prazna glava, brez `Bearer ` in `Basic` ne vrnejo uporabnika |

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
