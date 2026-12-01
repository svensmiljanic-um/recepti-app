# Uporabniške zgodbe v2

| ID    | Zgodba                              | Odgovorni član   |
|-------|-------------------------------------|------------------|
| US-04 | Registracija, prijava in odjava     | Sven Smiljanić   |
| US-05 | Lestvica najbolj všečkanih receptov | Žak Lipič        |
| US-06 |   | Luka Orešnik     |

## US-04: Registracija, prijava in odjava
**Odgovorni član:** Sven Smiljanić

**Prioriteta:** Visoka (druge zgodbe, ki zahtevajo prijavo ali vlogo, so odvisne od nje)

**Ocenjena zahtevnost naloge:** Visoka (backend in frontend)

**Povezava do GitHub issue:** [US-04: Registracija, prijava in odjava](https://github.com/svensmiljanic-um/recepti-app/issues/11)

**Zgodba:** Kot gost se želim registrirati in prijaviti, da lahko dodajam recepte in uporabljam druge funkcije, ki so namenjene registriranim uporabnikom.

**Sprejemni kriteriji:**
1. **Given:** nisem prijavljen in uporabniško ime »ana« še ne obstaja.  
   **When:** v oknu »Registracija« vpišem uporabniško ime »ana«, geslo »geslo123« in enako ponovljeno geslo ter pritisnem »Registriraj se«.  
   **Then:** prikaže se sporočilo »Registracija je uspešna. Zdaj se lahko prijaviš.« in okno preklopi na prijavo.

2. **Given:** račun »ana« z geslom »geslo123« obstaja.  
   **When:** v oknu »Prijava« vpišem »ana« in »geslo123« ter pritisnem »Prijava«.  
   **Then:** okno se zapre, na vrhu strani piše »Prijavljen kot ana (uporabnik)« in prikazan je gumb »Odjava«.

3. **Given:** prijavljen sem kot »ana«.  
   **When:** osvežim stran.  
   **Then:** ostanem prijavljen kot »ana«.

4. **Given:** prijavljen sem kot »ana«.  
   **When:** pritisnem »Odjava«.  
   **Then:** na vrhu piše »Nisi prijavljen (gost)« z gumboma »Prijava« in »Registracija«. Po osvežitvi strani sem še vedno odjavljen.

5. **Given:** nisem prijavljen (sem gost).  
   **When:** si ogledam stran z recepti.  
   **Then:** namesto obrazca za nov recept piše »Za dodajanje receptov se prijavi.«. Ko se prijavim, je obrazec viden in recept lahko dodam.

6. **Given:** račun »ana« obstaja.  
   **When:** v oknu »Prijava« vpišem »ana« in napačno geslo ter pritisnem »Prijava«.  
   **Then:** prikaže se sporočilo »Napačno uporabniško ime ali geslo.« in nisem prijavljen.

7. **Given:** račun »ana« obstaja.  
   **When:** poskusim registrirati uporabniško ime »ana«.  
   **Then:** prikaže se sporočilo »To uporabniško ime je že zasedeno.« in novega računa ni.

8. **Given:** odprto je okno »Registracija«.  
   **When:** vpišem geslo s 3 znaki ali dve različni gesli in pritisnem »Registriraj se«.  
   **Then:** prikaže se sporočilo »Geslo mora imeti vsaj 6 znakov.« oziroma »Gesli se ne ujemata.« in račun ni ustvarjen.

9. **Given:** nisem prijavljen.  
   **When:** zahtevo `POST /api/recepti` pošljem brez žetona (npr. iz Swaggerja).  
   **Then:** zahteva je zavrnjena s statusom 401 in recept ni shranjen.

**Podrobnosti implementacije:**
- Nova entiteta `Uporabnik` (tabela `uporabnik`) z `id`, `uporabniskoIme` (unikatno, 3 do 30 znakov, shranjeno z malimi črkami), `geslo` (zgoščena vrednost BCrypt, gesla v čistopisu ne shranjujemo) in `vloga` (`UPORABNIK` ali `ADMINISTRATOR`). `UporabnikRepository` ima metodi `findByUporabniskoIme` in `existsByUporabniskoIme`.
- V `pom.xml` je dodana odvisnost `spring-security-crypto` (samo BCrypt, brez celotnega Spring Security).
- Kontroler `PrijavaNadzorna` (`/api/auth`): `POST /registracija` (200, 400, 409), `POST /prijava` (200 z žetonom, 401; enako sporočilo za napačno ime in napačno geslo), `POST /odjava` (204) in `GET /jaz` (200 ali 401). Vsi end pointi imajo opis `@Operation`.
- `PrijavaStoritev` ob prijavi ustvari žeton (`UUID`) in ga hrani v pomnilniku (`ConcurrentHashMap`), zato se ob ponovnem zagonu zaledja vsi odjavijo. Metoda `najdiPrijavljenega(glava)` iz glave `Authorization: Bearer <žeton>` vrne uporabnika ali `null`; uporabljajo jo tudi drugi kontrolerji.
- `ReceptiNadzorna.dodajRecept` prebere glavo `Authorization` in brez prijave vrne 401.
- Nihče se ne more sam registrirati kot administrator: `ZacetniPodatki` ob zagonu ustvari uporabnika `admin`, če je nastavljena okoljska spremenljivka `ADMIN_GESLO` (geslo ni zapisano v kodi).
- Frontend (`App.jsx`): vrstica z gumbi »Prijava«, »Registracija« in »Odjava«, okno za prijavo in registracijo s preverjanjem vnosa že v obličju, žeton v `localStorage` in glava `Authorization` pri vseh zahtevah Axios. Ob zagonu se z `GET /api/auth/jaz` preveri veljavnost žetona. Obrazec za nov recept se prikaže samo prijavljenim.
- Omejitve glede na vlogo pri komentarjih in brisanju uvajata drugi zgodbi; ta zgodba zagotovi prijavo in podatek o vlogi.

**Naloge (sub-issues):**
- **US-04-T1 - Backend: registracija, prijava, odjava in preverjanje prijave.** Dodati entiteto `Uporabnik`, `UporabnikRepository`, `PrijavaStoritev`, `PrijavaNadzorna` z BCrypt, začetnega administratorja (`ZacetniPodatki`) in preverjanje prijave pri dodajanju recepta. **Odgovoren:** Sven Smiljanić.
- **US-04-T2 - Frontend: okno za prijavo in registracijo ter omejitev obrazca.** Dodati vrstico z uporabnikom in odjavo, okno za prijavo in registracijo, shranjevanje žetona ter prikaz obrazca za nov recept samo prijavljenim. **Odgovoren:** Sven Smiljanić.

## US-05: Lestvica najbolj všečkanih receptov

**Odgovorni član:** Žak Lipič

**Ocenjena zahtevnost naloge:** Srednja (backend in frontend)

**Povezava do GitHub issue:** [US-05: Lestvica najbolj všečkanih receptov](https://github.com/svensmiljanic-um/recepti-app/issues/14)

**Zgodba:** Kot uporabnik želim na domači strani videti lestvico najbolj všečkanih receptov, da lahko hitro odkrijem recepte, ki so všeč drugim uporabnikom.

**Sprejemni kriteriji:**
1. **Given:** v sistemu je vsaj 10 receptov z všečki.  
   **When:** uporabnik odpre domačo stran.  
   **Then:** prikaže se 10 receptov z največ všečki, razvrščenih od največ všečkanega do najmanj všečkanega.

2. **Given:** dva ali več receptov imata enako število všečkov.  
   **When:** se prikaže lestvica.  
   **Then:** recepti z enakim številom všečkov so razvrščeni po imenu po abecedi.

3. **Given:** manj kot 10 receptov ima vsaj en všeček.  
   **When:** uporabnik odpre domačo stran.  
   **Then:** prikažejo se vsi recepti z vsaj enim všečkom.

4. **Given:** noben recept še nima všečkov.  
   **When:** uporabnik odpre domačo stran.  
   **Then:** namesto lestvice se prikaže sporočilo »Lestvica še ni na voljo«.

5. **Given:** podatkov o receptih z všečki ni mogoče naložiti.  
   **When:** uporabnik odpre domačo stran.  
   **Then:** prikaže se sporočilo, da lestvice trenutno ni mogoče naložiti.

**Podrobnosti implementacije:**
- Lestvica se prikaže na domači strani in vsebuje največ 10 receptov.
- Backend vrne recepte, urejene po številu všečkov padajoče; pri enakem številu všečkov jih razvrsti po imenu naraščajoče.
- V lestvico so vključeni samo recepti z vsaj enim všečkom.
- Frontend prikaže ime recepta in število všečkov. Ime recepta vodi do njegove podrobne strani.
- Če ni receptov z všečki ali pride do napake pri nalaganju, frontend prikaže ustrezno sporočilo.

**Naloge (sub-issues):**
- **US-05-T1 - Backend: pridobivanje najbolje všečkanih receptov.** Dodati poizvedbo oziroma API, ki vrne do 10 receptov, urejenih po številu všečkov. **Odgovoren:** Žak Lipič.
- **US-05-T2 - Frontend: prikaz lestvice na domači strani.** Dodati lestvico, povezave do receptov ter prikaz stanja brez rezultatov in napake pri nalaganju. **Odgovoren:** Žak Lipič.

## US-06: