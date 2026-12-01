# Uporabniške zgodbe v2

| ID    | Zgodba                        | Odgovorni član   |
|-------|-------------------------------|------------------|
| US-04 |   | Sven Smiljanić   |
| US-05 | Lestvica najbolj všečkanih receptov | Žak Lipič  |
| US-06 |   | Luka Orešnik     |

## US-04:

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
- **US-05-T1 — Backend: pridobivanje najbolje všečkanih receptov.** Dodati poizvedbo oziroma API, ki vrne do 10 receptov, urejenih po številu všečkov. **Odgovoren:** Žak Lipič.
- **US-05-T2 — Frontend: prikaz lestvice na domači strani.** Dodati lestvico, povezave do receptov ter prikaz stanja brez rezultatov in napake pri nalaganju. **Odgovoren:** Žak Lipič.

## US-06: