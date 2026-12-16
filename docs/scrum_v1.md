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

| Issue | Naloga                                         | Odgovorni član                          | Ocena (story points) | Povezava                                                              |
|---|------------------------------------------------|-----------------------------------------|----------------------|-----------------------------------------------------------------------|
| US-08 | Uporabniška zgodba in koordinacija             | Sven Smiljanić, Žak Lipič, Luka Orešnik | —                    | [US-08](https://github.com/svensmiljanic-um/recepti-app/issues/26)    |
| US-08-T1 | Backend: shranjevanje osnovnega števila porcij | Sven Smiljanić                          | 5                    | [US-08-T1](https://github.com/svensmiljanic-um/recepti-app/issues/27) |
| US-08-T2 | Frontend: izbira porcij in preračun sestavin | Žak Lipič | 8                    | [US-08-T2](https://github.com/svensmiljanic-um/recepti-app/issues/28) |
| US-08-T3 | Testiranje: unit testi za število porcij v zaledju | Luka Orešnik | 5                    | [US-08-T3](https://github.com/svensmiljanic-um/recepti-app/issues/29) |

### Zapis Planning Pokra
V pomoč nam je bila spletna stran: [Planning poker Online](https://planningpokeronline.com/).

| Naloga | Glasovi članov                   | Povprečje v orodju | Dogovorjena ocena (story points) |
|---|----------------------------------|-------------------:|---------------------------------:|
| US-08-T1 | Sven: 3 <br/>Žak: 5 <br/>Luka: 5 | 4,3 | 5 |
| US-08-T2 | Sven: 8 <br/>Žak: 3 <br/>Luka: 13 | 8 | 8 |
| US-08-T3 | Sven: 8 <br/>Žak: 8 <br/>Luka: 3 | 6,3 | 5 |

Končne ocene so vrednosti, dogovorjene in prikazane na karticah v PlanningPokerOnline. Povprečja so ločen informativni prikaz orodja.
![planningpoker1.png](planningpoker1.png)
![planningpoker2.png](planningpoker2.png)
![planningpoker3.png](planningpoker3.png)

## Podrobnosti implementacije

### US-08-T1 – Backend: shranjevanje osnovnega števila porcij (Sven Smiljanić)

- Entiteta `Recepti` hrani polje `porcije`; novi recepti imajo privzeto 4 porcije.
- API vrne shranjeno število porcij. Pri starih receptih brez vrednosti se uporabi privzeta vrednost 4.
- `POST` in `PUT` sprejmeta pozitivno celo število; vrednost pod 1 zavrneta s statusom HTTP 400.
- Pri posodobitvi se shrani tudi nova vrednost `porcije`.

### US-08-T2 - Frontend: izbira porcij in preračun sestavin (Žak Lipič)

- Obrazec za dodajanje in urejanje recepta vsebuje vnos osnovnega števila porcij. Privzeta vrednost je 4, vnos pa je celo število, večje od 0.
- Pri urejanju se prikaže shranjeno število porcij; frontend ga skupaj z ostalimi podatki pošlje zaledju.
- V podrobnostih recepta uporabnik vidi osnovno število porcij in lahko izbere ciljno število porcij.
- Ob spremembi ciljnega števila se preračunane količine prikažejo takoj, brez ponovnega nalaganja strani.
- Frontend prepozna začetne količine v obliki celega števila, decimalnega števila (tudi z decimalno vejico) ali ulomka. Enote in preostalo besedilo sestavine ohrani; vrstice brez prepoznane količine pusti nespremenjene.
- Preračun se izvede samo pri prikazu in ne spremeni shranjenega besedila sestavin.

### US-08-T3 – Testiranje porcij v zaledju (Luka Orešnik)

- Testi so v `backend/src/test/java/recepti/PorcijeReceptovTest.java` in kličejo `ReceptiNadzorna` neposredno; repozitoriji so Mockito ponaredki (`@Mock`), zato testi ne potrebujejo baze.
- Pozitivni primer: dodajanje recepta z veljavnim številom porcij (6) vrne 200 in shrani vrednost.
- Negativna primera: število porcij 0 pri dodajanju vrne 400 in se ne shrani; neveljavna vrednost pri posodobitvi vrne 400 in recept ostane nespremenjen.
- Mejni primer: recept brez shranjenega števila porcij (`null`) se obravnava kot recept za 4 porcije.
- Tako so preverjeni sprejemni kriteriji 1, 9 in 10.

# EPIC ocena specifikacije

Skupina je specifikacijo zgodbe US-08 ročno ocenila po dimenzijah Interpretable (I) in Compartmentalized (C). Ocenili smo dokumentacijo skupaj z ustreznimi deli repozitorija. Ocene smo uskladili 16. 12. 2026.

Lestvica:
1 - sploh se ne strinjam
2 - ne strinjam se
3 - niti se strinjam niti se ne strinjam
4 - strinjam se
5 - popolnoma se strinjam

Pri vsakem kriteriju smo izbrali oceno od 1 do 5 in zapisali razlog za našo odločitev.

## Interpretable (I)

| Kriterij | Ocena 1 - 5 | Utemeljitev skupine                                                                                                                                            |
|---|------------:|----------------------------------------------------------------------------------------------------------------------------------------------------------------|
| I1.1 Standardizirana struktura dokumenta | 4 | Dokument ima jasne dele za zgodbo, kriterije, Issues, implementacijo in EPIC. Podobno je README razdeljen na funkcionalnosti, podatkovni model in API.         |
| I1.2 Stabilni, enolični identifikatorji zahtev | 4 | Zgodba in naloge imajo oznake US-08 ter US-08-T1/T2/T3, kriteriji pa so oštevilčeni. Posamezni kriteriji nimajo svojih ID-jev, zato smo oceno pustili pod 5.   |
| I1.3 Izrecna opredelitev predloge in njeno uveljavljanje | 2 | Struktura dokumenta je jasna, vendar v projektu nimamo formalne predloge ali preverjanja, ki bi zagotovilo, da so vsi razdelki vedno izpolnjeni.               |
| I2.1 Standardizirana terminologija in definicije pojmov | 4 | V specifikaciji ločimo osnovne in ciljne porcije ter zapišemo formulo. Tudi README razloži porcije in količine sestavin.                                       |
| I2.2 Enotna raba identifikatorjev in zapisa | 4 | Oznake zgodbe, podnalog in povezave do Issues uporabljamo dosledno. Sprejemni kriteriji so zapisani v enotnem oštevilčenem seznamu.                            |
| I2.3 Povezave med artefakti in sledljivost | 4 | Scrum dokument povezuje zgodbo z Issues #26 – #29, README pa vodi do Scrum dokumenta. Koda označuje frontend nalogo, test pa pokriva porcijsko funkcionalnost. |
| I2.4 Dosledna organizacijska struktura | 4 | README, Scrum dokument in Issues jasno ločujejo opis izdelka od nalog in izvedbenih podrobnosti.                                                               |
| I3.1 Strukturirana organizacija dokumenta | 4 | Naslovi, seznami in tabele omogočajo, da hitro najdemo kriterije, naloge in EPIC oceno.                                                                        |
| I3.2 Kontekst in navigacija med dokumenti | 4 | Iz README-ja je povezava do Scrum dokumenta, v njem pa so neposredne povezave do Issues.                                                                       |
| I3.3 Podpora razumevanju | 4 | Formula in primeri zapisov sestavin pojasnijo, kako naj se količine preračunajo in kaj se zgodi z vrsticami brez količine.                                     |

## Compartmentalized (C)

| Kriterij | Ocena 1 - 5 | Utemeljitev skupine |
|---|------------:|---|
| C1.1 Specifikacija vedenja izdelka | 4 | Kriteriji določajo vnos osnovnih porcij, izbiro ciljnih porcij in preračun. Pojasnijo tudi, da shranjene sestavine ostanejo nespremenjene. |
| C1.2 Ločevanje zahtev izdelka in projektnih vprašanj | 4 | Funkcionalne zahteve so v svojem razdelku, dodelitve, Planning Poker in statusi table pa so opisani ločeno. |
| C1.3 Sledljiv prehod iz zahtev v implementacijo | 4 | Zgodba je razdeljena na naloge za backend, frontend in teste, vsaka ima svoj Issue. |
| C2.1 Tehnični kontekst in temelji implementacije | 4 | README predstavi uporabljene tehnologije, API in podatkovni model. Scrum dokument opiše formulo, privzete porcije in obseg preračuna. |
| C2.2 Načrtovanje implementacije in organizacija nalog | 2 | Naloge, odgovorni člani in dogovorjene ocene so zapisani. Glasovi so se pri nekaterih nalogah precej razlikovali, v dokumentu pa nismo podrobno zapisali, kako smo razlike razrešili. |
| C2.3 Sledljivost med zahtevami in implementacijo | 4 | Issues razdelijo zgodbo na backend, frontend in teste. Ti deli so vidni tudi v kodi in testih, README pa opisuje polje `porcije` v API-ju in podatkovnem modelu. |
| C2.4 Podatkovni model in načrtovanje njegovega razvoja | 3 | Polje `porcije` in privzeta vrednost sta opisana v specifikaciji, kodi in README-ju. Podrobnega načrta za spremembo obstoječe baze pa ni. |
