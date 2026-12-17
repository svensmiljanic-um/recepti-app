# US-08: Prilagajanje količin sestavin številu porcij
## Uporabniška zgodba

Kot uporabnik želim prilagoditi količine sestavin glede na število porcij, pri čemer se vse količine samodejno preračunajo, da lahko recept pripravim za različno število oseb.

## Sprejemni kriteriji

Kriteriji so zapisani v obliki **Given / When / Then**, vsak ima svoj identifikator in ga je mogoče preveriti z ročnim ali avtomatskim testom. Količine se preračunajo po formuli `nova količina = osnovna količina × ciljne porcije / osnovne porcije`.

### US-08-K1: Vnos osnovnega števila porcij
- **Given:** odprt je obrazec za dodajanje ali urejanje recepta.
- **When:** vnesem število porcij 6 in shranim recept.
- **Then:** se recept shrani s 6 porcijami in ob ogledu recepta je kot osnovno število porcij prikazano 6.

### US-08-K2: Privzeto število porcij
- **Given:** dodajam nov recept in polja za porcije ne spremenim, ali pa odprem star recept, ki ima shranjeno število porcij prazno.
- **When:** shranim oziroma odprem recept.
- **Then:** se kot osnovno število porcij uporabi 4.

### US-08-K3: Zavrnitev neveljavnega števila porcij
- **Given:** odprt je obrazec za dodajanje ali urejanje recepta.
- **When:** vnesem število porcij 0 ali negativno število in shranim.
- **Then:** se recept ne shrani, sprememba se ne zapiše v bazo, API pa vrne HTTP 400.

### US-08-K4: Preračun celih in decimalnih količin
- **Given:** odprt je recept za 4 porcije s sestavinama `200 g moke` in `1,5 dl mleka`.
- **When:** ciljno število porcij nastavim na 8.
- **Then:** se prikažeta `400 g moke` in `3 dl mleka`, in to takoj, brez ponovnega nalaganja strani.

### US-08-K5: Preračun ulomkov
- **Given:** odprt je recept za 4 porcije s sestavino `1/2 žlička soli`.
- **When:** ciljno število porcij nastavim na 8.
- **Then:** se prikaže `1 žlička soli`.

### US-08-K6: Ohranitev besedila in sestavin brez količine
- **Given:** odprt je recept za 4 porcije s sestavinama `200 g moke` in `sol po okusu`.
- **When:** ciljno število porcij nastavim na 8.
- **Then:** enota `g` in besedilo `moke` ostaneta ohranjena, vrstica `sol po okusu` pa ostane popolnoma nespremenjena.

### US-08-K7: Preračun ne spremeni shranjenega recepta
- **Given:** v oknu recepta sem ciljno število porcij spremenil iz 4 na 8.
- **When:** okno zaprem in recept znova odprem (ali osvežim stran).
- **Then:** so sestavine spet prikazane v izvirni obliki (`200 g moke`) za osnovno število porcij.

### Pokritost kriterijev z nalogami

| Kriterij | Backend (US-08-T1) | Frontend (US-08-T2) | Testi (US-08-T3) |
|---|:---:|:---:|:---:|
| US-08-K1 | ✔ | ✔ | ✔ |
| US-08-K2 | ✔ | ✔ | ✔ |
| US-08-K3 | ✔ | ✔ | ✔ |
| US-08-K4 |  | ✔ |  |
| US-08-K5 |  | ✔ |  |
| US-08-K6 |  | ✔ |  |
| US-08-K7 |  | ✔ |  |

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
- Tako so preverjeni sprejemni kriteriji US-08-K1, US-08-K2 in US-08-K3.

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
| I1.2 Stabilni, enolični identifikatorji zahtev | 5 | Zgodba, naloge in sprejemni kriteriji imajo stabilne oznake US-08, US-08-T1/T2/T3 in US-08-K1 do K7, ki jih lahko navajamo v Issues, kodi in testih. |
| I1.3 Izrecna opredelitev predloge in njeno uveljavljanje | 2 | Struktura dokumenta je jasna, vendar v projektu nimamo formalne predloge ali preverjanja, ki bi zagotovilo, da so vsi razdelki vedno izpolnjeni.               |
| I2.1 Standardizirana terminologija in definicije pojmov | 4 | V specifikaciji ločimo osnovne in ciljne porcije ter zapišemo formulo. Tudi README razloži porcije in količine sestavin.                                       |
| I2.2 Enotna raba identifikatorjev in zapisa | 4 | Oznake zgodbe, podnalog in povezave do Issues uporabljamo dosledno. Sprejemni kriteriji so zapisani v enotnem oštevilčenem seznamu.                            |
| I2.3 Povezave med artefakti in sledljivost | 4 | Scrum dokument povezuje zgodbo z Issues #26 – #29, tabela pokritosti povezuje kriterije K1–K7 z nalogami, README pa vodi do Scrum dokumenta. Koda označuje frontend nalogo, test pa pokriva porcijsko funkcionalnost. |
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