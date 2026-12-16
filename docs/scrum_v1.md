# US-08: Prilagajanje količin sestavin številu porcij
## Uporabniška zgodba

Kot uporabnik želim prilagoditi količine sestavin glede na število porcij, pri čemer se vse količine samodejno preračunajo, da lahko recept pripravim za različno število oseb.

## Sprejemni kriteriji

1. Ob dodajanju ali urejanju recepta lahko določim osnovno število porcij, ki mora biti celo število, večje od 0.
2. Ob ogledu recepta vidim osnovno število porcij, za katere so zapisane sestavine.
3. Ko izberem drugo ciljno število porcij, se količine sestavin preračunajo po formuli:

   `preračunana količina = osnovna količina × ciljne porcije / osnovne porcije`

4. Preračunane količine se prikažejo brez ponovnega nalaganja strani.
5. Prepoznajo se količine na začetku vrstice, zapisane kot celo število, decimalno število ali ulomek, na primer `200 g moke`, `1,5 dl mleka` ali `1/2 žličke soli`.
6. Enota in preostalo besedilo sestavine po preračunu ostaneta ohranjena.
7. Vrstice brez prepoznane začetne količine ostanejo nespremenjene.
8. Preračun ne spremeni shranjenih osnovnih sestavin.
9. Recepti brez shranjenega števila porcij se obravnavajo kot recepti za 4 porcije.
10. API za neveljavno število porcij vrne HTTP 400.

## GitHub Issues in razdelitev nalog

Na GitHub Project tabli uporabljamo statuse: To Do, Doing in Done.

| Issue | Naloga                                         | Odgovorni član                          | Planning Poker ocena | Povezava |
|---|------------------------------------------------|-----------------------------------------|---------------------|---|
| US-08 | Uporabniška zgodba in koordinacija             | Sven Smiljanić, Žak Lipič, Luka Orešnik | [ocena]             | [US-08](https://github.com/svensmiljanic-um/recepti-app/issues/26) |
| US-08-T1 | Backend: shranjevanje osnovnega števila porcij | Sven Smiljanić                          | [ocena]             | [US-08-T1](https://github.com/svensmiljanic-um/recepti-app/issues/27) |
| US-08-T2 | Frontend: izbira porcij in preračun sestavin | Žak Lipič | [ocena] | [US-08-T2](https://github.com/svensmiljanic-um/recepti-app/issues/28) |
| US-08-T3 | Testiranje: unit testi za število porcij v zaledju | Luka Orešnik | [ocena] | [US-08-T3](https://github.com/svensmiljanic-um/recepti-app/issues/29) |

### Zapis Planning Pokra

| Naloga | Glasovi članov                | Končna ocena | Opombe |
|---|-------------------------------|---|---|
| US-08-T1 | [Sven: __, Žak: __, Luka: __] | [ocena] | [dogovor ali razlog za razlike] |
| US-08-T2 | [Sven: __, Žak: __, Luka: __] | [ocena] | [dogovor ali razlog za razlike] |
| US-08-T3 | [Sven: __, Žak: __, Luka: __] | [ocena] | [dogovor ali razlog za razlike] |

## Podrobnosti implementacije

- Backend shrani osnovno število porcij skupaj z receptom in ga vrne prek API-ja.
- Frontend omogoči vnos osnovnega števila porcij in izbiro ciljnega števila porcij.
- Frontend izračuna prikazane količine iz shranjenih osnovnih količin.
- Preračunane vrednosti se ne shranijo čez izvirno besedilo sestavin.

### US-08-T2 – Frontend: izbira porcij in preračun sestavin (Žak Lipič)

- Obrazec za dodajanje in urejanje recepta vsebuje vnos osnovnega števila porcij. Privzeta vrednost je 4, vnos pa je celo število, večje od 0.
- Pri urejanju se prikaže shranjeno število porcij; frontend ga skupaj z ostalimi podatki pošlje zaledju.
- V podrobnostih recepta uporabnik vidi osnovno število porcij in lahko izbere ciljno število porcij.
- Ob spremembi ciljnega števila se preračunane količine prikažejo takoj, brez ponovnega nalaganja strani.
- Frontend prepozna začetne količine v obliki celega števila, decimalnega števila (tudi z decimalno vejico) ali ulomka. Enote in preostalo besedilo sestavine ohrani; vrstice brez prepoznane količine pusti nespremenjene.
- Preračun se izvede samo pri prikazu in ne spremeni shranjenega besedila sestavin.

### US-08-T3 – Testiranje: unit testi za število porcij v zaledju (Luka Orešnik)

- Testi so v `backend/src/test/java/recepti/PorcijeReceptovTest.java` in kličejo `ReceptiNadzorna` neposredno; repozitoriji so Mockito ponaredki (`@Mock`), zato testi ne potrebujejo baze.
- Pozitivni primer: dodajanje recepta z veljavnim številom porcij (6) vrne 200 in shrani vrednost.
- Negativna primera: število porcij 0 pri dodajanju vrne 400 in se ne shrani; neveljavna vrednost pri posodobitvi vrne 400 in recept ostane nespremenjen.
- Mejni primer: recept brez shranjenega števila porcij (`null`) se obravnava kot recept za 4 porcije.
- Tako so preverjeni sprejemni kriteriji 1, 9 in 10.

# EPIC ocena specifikacije

Ocenjujemo specifikacijo zgodbe US-08 po dimenzijah Interpretable (I) in Compartmentalized (C).

Lestvica:
1 – sploh se ne strinjam
2 – ne strinjam se
3 – niti se strinjam niti se ne strinjam
4 – strinjam se
5 – popolnoma se strinjam

Ocene in utemeljitve je skupina določila ročno dne [datum].

## Interpretable (I)

| Kriterij | Ocena 1–5 | Utemeljitev skupine |
|---|---:|---|
| I1.1 Standardizirana struktura dokumenta | [ ] | [Zakaj ste izbrali to oceno?] |
| I1.2 Stabilni, enolični identifikatorji zahtev | [ ] | [Utemeljitev] |
| I1.3 Izrecna opredelitev predloge in njeno uveljavljanje | [ ] | [Utemeljitev] |
| I2.1 Standardizirana terminologija in definicije pojmov | [ ] | [Utemeljitev] |
| I2.2 Enotna raba identifikatorjev in zapisa | [ ] | [Utemeljitev] |
| I2.3 Povezave med artefakti in sledljivost | [ ] | [Utemeljitev] |
| I2.4 Dosledna organizacijska struktura | [ ] | [Utemeljitev] |
| I3.1 Strukturirana organizacija dokumenta | [ ] | [Utemeljitev] |
| I3.2 Kontekst in navigacija med dokumenti | [ ] | [Utemeljitev] |
| I3.3 Podpora razumevanju | [ ] | [Utemeljitev] |

## Compartmentalized (C)

| Kriterij | Ocena 1–5 | Utemeljitev skupine |
|---|---:|---|
| C1.1 Specifikacija vedenja izdelka | [ ] | [Utemeljitev] |
| C1.2 Ločevanje zahtev izdelka in projektnih vprašanj | [ ] | [Utemeljitev] |
| C1.3 Sledljiv prehod iz zahtev v implementacijo | [ ] | [Utemeljitev] |
| C2.1 Tehnični kontekst in temelji implementacije | [ ] | [Utemeljitev] |
| C2.2 Načrtovanje implementacije in organizacija nalog | [ ] | [Utemeljitev] |
| C2.3 Sledljivost med zahtevami in implementacijo | [ ] | [Utemeljitev] |
| C2.4 Podatkovni model in načrtovanje njegovega razvoja | [ ] | [Utemeljitev] |
