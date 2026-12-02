# Uporabniške zgodbe v2

| ID    | Zgodba                              | Odgovorni član   |
|-------|-------------------------------------|------------------|
| US-04 | Registracija, prijava in odjava     | Sven Smiljanić   |
| US-05 | Lestvica najbolj všečkanih receptov | Žak Lipič        |
| US-06 | Komentiranje receptov               | Luka Orešnik     |
| US-07 | Brisanje komentarjev in receptov (administrator) | Luka Orešnik     |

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

## US-06: Komentiranje receptov

**Odgovorni član:** Luka Orešnik

**Prioriteta:** Visoka (komentarji so del vizije aplikacije, na njih se opira tudi zgodba US-07)

**Ocenjena zahtevnost naloge:** Visoka (backend in frontend, nova entiteta in nov kontroler)

**Povezava do GitHub issue:** [US-06: Komentiranje receptov](https://github.com/svensmiljanic-um/recepti-app/issues/17)

**Zgodba:** Kot registriran uporabnik želim pod receptom napisati komentar, da z drugimi delim mnenje ali nasvet o jedi.

**Sprejemni kriteriji:**
1. **Given:** prijavljen sem kot »ana«, odprt je recept »Bučna juha« brez komentarjev.  
   **When:** v polje za komentar vpišem »Odlično z ingverjem!« in pritisnem »Objavi komentar«.  
   **Then:** pod receptom se prikaže komentar z avtorjem »ana«, datumom in uro objave ter besedilom »Odlično z ingverjem!«, naslov razdelka se spremeni v »Komentarji (1):«, polje za komentar pa je prazno.

2. **Given:** recept ima starejši komentar uporabnika »ana« in novejši komentar uporabnika »bor«.  
   **When:** odprem recept.  
   **Then:** komentar uporabnika »bor« je prikazan nad komentarjem uporabnika »ana«.

3. **Given:** nisem prijavljen (sem gost) in odprt je recept s komentarji.  
   **When:** pogledam razdelek »Komentarji«.  
   **Then:** komentarji so vidni, polja za vpis komentarja ni, namesto njega piše »Za komentiranje se prijavi.«.

4. **Given:** prijavljen sem in odprt je recept z 2 komentarjema.  
   **When:** polje za komentar pustim prazno ali vpišem samo presledke in pritisnem »Objavi komentar«.  
   **Then:** prikaže se sporočilo »Komentar ne sme biti prazen.« in število komentarjev ostane 2.

5. **Given:** prijavljen sem in odprt je recept z 2 komentarjema.  
   **When:** vpišem besedilo z 501 znakom in pritisnem »Objavi komentar«.  
   **Then:** števec kaže »501 / 500«, prikaže se sporočilo »Komentar je predolg (največ 500 znakov).« in število komentarjev ostane 2. Komentar z natanko 500 znaki se shrani.

6. **Given:** prijavljen sem in v polje za komentar sem vpisal besedilo.  
   **When:** pritisnem »Prekliči«.  
   **Then:** polje je prazno in komentar ni shranjen.

7. **Given:** prijavljen sem, zaledje pa ni dosegljivo.  
   **When:** pritisnem »Objavi komentar«.  
   **Then:** prikaže se sporočilo »Komentarja ni bilo mogoče shraniti.«, vpisano besedilo ostane v polju.

8. **Given:** nisem prijavljen.  
   **When:** zahtevo `POST /api/recepti/{id}/komentarji` pošljem brez žetona (npr. iz Swaggerja).  
   **Then:** zahteva je zavrnjena s statusom 401 in komentar ni shranjen. Za recept, ki ne obstaja, prijavljen uporabnik dobi status 404.

**Podrobnosti implementacije:**
- Nova entiteta `Komentar` (tabela `komentar`) z `id`, `receptId` (id recepta, ki mu komentar pripada), `avtor` (uporabniško ime prijavljenega uporabnika), `besedilo` (največ 500 znakov) in `cas` (datum in ura objave, zaokrožena na sekundo). Tabelo ob zagonu ustvari Hibernate (`ddl-auto=update`), obstoječe tabele se ne spremenijo.
- `KomentarRepository` ima metodi `findByReceptIdOrderByCasDescIdDesc` (najnovejši komentar je prvi) in `deleteByReceptId`.
- Kontroler `KomentarNadzorna` (`/api/recepti/{receptId}/komentarji`): `GET` vrne seznam komentarjev (200 ali 404, če recept ne obstaja), `POST` doda komentar (200, 400 pri praznem ali predolgem besedilu, 401 brez prijave, 404). Prijavo preveri z `PrijavaStoritev.najdiPrijavljenega`, avtor komentarja je vedno prijavljeni uporabnik, ne podatek iz zahteve. Besedilo se pred shranjevanjem odreže presledkov. Napake vrne kot `{"sporocilo": "..."}`, enako kot `PrijavaNadzorna`. Vsi end pointi imajo opis `@Operation`.
- Zahteva za dodajanje je zapis (`record`) `KomentarZahteva` z enim poljem `besedilo`.
- Frontend (`App.jsx`): razdelek »Komentarji« v oknu z receptom. Komentarji se naložijo ob odprtju okna. Prijavljen uporabnik vidi obrazec s števcem znakov in gumboma »Objavi komentar« in »Prekliči«, gost vidi povabilo k prijavi. Vnos se preveri že v obličju (prazen, predolg), nato še v zaledju. Ob napaki se vneseno besedilo ohrani.
- Izbris komentarjev ureja zgodba US-07.

**Naloge (sub-issues):**
- **US-06-T1 - Backend: entiteta, repozitorij in kontroler za komentarje.** Dodati `Komentar`, `KomentarRepository`, `KomentarZahteva` in `KomentarNadzorna` z end pointoma za branje in dodajanje komentarjev ter preverjanjem prijave in vnosa. **Odgovoren:** Luka Orešnik.
- **US-06-T2 - Frontend: razdelek za komentarje v oknu z receptom.** Dodati prikaz komentarjev, obrazec za komentiranje, števec znakov, preklic vnosa in prikaz napak. **Odgovoren:** Luka Orešnik.

## US-07: Brisanje komentarjev in receptov (administrator)

**Odgovorni član:** Luka Orešnik

**Prioriteta:** Srednja (skrbi za primerno vsebino, brez nje aplikacija deluje)

**Ocenjena zahtevnost naloge:** Srednja (backend in frontend, preverjanje vloge)

**Povezava do GitHub issue:** [US-07: Brisanje komentarjev in receptov (administrator)](https://github.com/svensmiljanic-um/recepti-app/issues/20)

**Zgodba:** Kot administrator želim izbrisati neprimerne komentarje in recepte, da vsebina aplikacije ostane primerna.

**Sprejemni kriteriji:**
1. **Given:** prijavljen sem kot administrator in odprt je recept z 2 komentarjema.  
   **When:** pri komentarju pritisnem »Izbriši komentar« in izbiro potrdim.  
   **Then:** komentar izgine, naslov razdelka se spremeni v »Komentarji (1):«, recept in drugi komentar se ne spremenita.

2. **Given:** prijavljen sem kot administrator.  
   **When:** pri komentarju ali receptu pritisnem gumb za brisanje, v pogovornem oknu pa izberem preklic.  
   **Then:** komentar oziroma recept ostane nespremenjen.

3. **Given:** prijavljen sem kot administrator, recept »Bučna juha« ima 2 komentarja in je v lestvici Top 10.  
   **When:** pri receptu v seznamu pritisnem »Izbriši« in izbiro potrdim.  
   **Then:** prikaže se sporočilo »Recept je izbrisan.«, recept izgine iz seznama in lestvice Top 10, njegovi komentarji so izbrisani (zahteva `GET /api/recepti/{id}/komentarji` vrne 404).

4. **Given:** prijavljen sem kot navaden uporabnik »ana« ali pa sem gost.  
   **When:** pogledam seznam receptov in komentarje pod receptom.  
   **Then:** gumbov »Izbriši« in »Izbriši komentar« ni.

5. **Given:** prijavljen sem kot navaden uporabnik »ana«.  
   **When:** zahtevo `DELETE /api/recepti/{id}` ali `DELETE /api/recepti/{id}/komentarji/{komentarId}` pošljem z njenim žetonom (npr. iz Swaggerja).  
   **Then:** zahteva je zavrnjena s statusom 403, recept in komentar ostaneta. Brez žetona je status 401.

6. **Given:** prijavljen sem kot administrator, recept je medtem izbrisan (npr. v drugem zavihku).  
   **When:** pritisnem »Izbriši« in izbiro potrdim.  
   **Then:** prikaže se sporočilo »Recept je že izbrisan.« in seznam se osveži.

7. **Given:** prijavljen sem kot administrator, zaledje pa ni dosegljivo.  
   **When:** pritisnem »Izbriši« in izbiro potrdim.  
   **Then:** prikaže se sporočilo »Recepta ni bilo mogoče izbrisati.« in recept ostane v seznamu.

**Podrobnosti implementacije:**
- Vloga prijavljenega uporabnika je polje `vloga` v `Uporabnik` (`UPORABNIK` ali `ADMINISTRATOR`), ki ga vrne `PrijavaStoritev.najdiPrijavljenega` (zgodba US-04). Administrator se ustvari ob zagonu s spremenljivko `ADMIN_GESLO`.
- `DELETE /api/recepti/{id}` (`ReceptiNadzorna.izbrisiRecept`) zdaj zahteva prijavo: brez žetona vrne 401, za uporabnika brez vloge administratorja 403, za neobstoječ recept 404, sicer 204. Brisanje recepta in njegovih komentarjev (`KomentarRepository.deleteByReceptId`) poteka v eni transakciji (`@Transactional`), zato ne ostanejo komentarji brez recepta.
- Nov end point `DELETE /api/recepti/{receptId}/komentarji/{komentarId}` v `KomentarNadzorna`: 401 brez prijave, 403 za uporabnika brez vloge administratorja, 404, če komentar ne obstaja ali ne pripada temu receptu, sicer 204.
- Frontend (`App.jsx`): gumba »Izbriši« in »Izbriši komentar« se prikažeta samo, če je `uporabnik.vloga === 'ADMINISTRATOR'`. Pred brisanjem se prikaže potrditveno okno. Po brisanju recepta se osvežita seznam in lestvica Top 10. Sporočila o uspehu in napaki (401, 403, 404, druga napaka) se prikažejo nad seznamom oziroma v razdelku komentarjev.
- Urejanja receptov ta zgodba ne spreminja.

**Naloge (sub-issues):**
- **US-07-T1 - Backend: brisanje recepta in komentarja samo za administratorja.** Dodati preverjanje vloge v `izbrisiRecept`, brisanje komentarjev ob brisanju recepta in end point za brisanje komentarja. **Odgovoren:** Luka Orešnik.
- **US-07-T2 - Frontend: gumba za brisanje samo za administratorja.** Prikazati gumba za brisanje samo administratorju, dodati potrditev, osveževanje seznama in lestvice ter sporočila o napakah. **Odgovoren:** Luka Orešnik.
