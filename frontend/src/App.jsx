import { useState, useEffect } from 'react';
import axios from 'axios';
import './App.css';

const API_URL = 'http://localhost:8080/api/recepti';
const AUTH_URL = 'http://localhost:8080/api/auth';
const VELIKOST_STRANI = 3; // število receptov na eni strani
const MAX_KOMENTAR = 500;

// besedilo sestavin razdeli na posamezne sestavine: po novih vrsticah, podpičjih in vejicah
// vejica med dvema številkama (npr. 1,5 dl) ostane, ker je decimalna vejica
function razdeliSestavine(besedilo) {
    return besedilo
        .split(/\n|;|(?<!\d),|,(?!\d)/)
        .map((sestavina) => sestavina.trim())
        .filter((sestavina) => sestavina !== '');
}

// US-08-T2: preračun začetne količine sestavine za izbrano število porcij.
// Količine na začetku vrstice sprejme kot celo število, decimalno število ali ulomek.
function prilagodiKolicinoSestavine(sestavina, osnovnePorcije, ciljnePorcije) {
    // Pri neveljavnem številu porcij količino pustimo nespremenjeno.
    if (!Number.isInteger(ciljnePorcije) || ciljnePorcije < 1 || osnovnePorcije < 1) {
        return sestavina;
    }

    // Iz besedila sestavine zajamemo začetno količino in preostanek vrstice.
    const ujemanje = sestavina.match(/^(\d+\s*\/\s*\d+|\d+(?:[.,]\d+)?)(.*)$/);
    if (!ujemanje) {
        // Če se vrstica ne začne s podprto količino, jo prikažemo takšno kot je.
        return sestavina;
    }

    // Presledke odstranimo samo iz zapisa količine, da lahko pretvorimo tudi "1 / 2".
    const zapisKolicine = ujemanje[1].replace(/\s/g, '');
    let osnovnaKolicina;
    if (zapisKolicine.includes('/')) {
        // Ulomek pretvorimo v decimalno število; imenovalec 0 ni veljaven.
        const [stevec, imenovalec] = zapisKolicine.split('/').map(Number);
        if (imenovalec === 0) {
            return sestavina;
        }
        osnovnaKolicina = stevec / imenovalec;
    } else {
        // Decimalno vejico zamenjamo s piko, da jo JavaScript lahko pretvori v število.
        osnovnaKolicina = Number(zapisKolicine.replace(',', '.'));
    }

    // Količino prilagodimo razmerju porcij in jo oblikujemo z decimalno vejico za slovenščino.
    const preračunana = osnovnaKolicina * ciljnePorcije / osnovnePorcije;
    const prikazanaKolicina = new Intl.NumberFormat('sl-SI', { maximumFractionDigits: 3 }).format(preračunana);
    // Za novo količino dodamo nespremenjeno enoto in ostalo besedilo sestavine.
    return `${prikazanaKolicina}${ujemanje[2]}`;
}

function App() {
    const [recipes, setRecipes] = useState([]); // recepti na trenutni strani
    const [topRecipes, setTopRecipes] = useState([]); // lestvica najbolj všečkanih receptov
    const [topLoading, setTopLoading] = useState(true);
    const [topError, setTopError] = useState(false);
    const [editingId, setEditingId] = useState(null); // id, ki ga urejamo

    const [iskanje, setIskanje] = useState(''); // besedilo v iskalnem polju
    const [filterKategorija, setFilterKategorija] = useState(''); // izbrana kategorija za filtriranje
    const [stran, setStran] = useState(0); // trenutna stran (prva je 0)
    const [skupajStrani, setSkupajStrani] = useState(0); // koliko strani je skupaj
    const [skupajRecepti, setSkupajRecepti] = useState(0); // koliko receptov je skupaj

    const [kategorije, setKategorije] = useState([]); // seznam kategorij iz backenda (fiksen)
    const [napakaKategorije, setNapakaKategorije] = useState(false); // true, če kategorij ni bilo mogoče naložiti

    const [vseckani, setVseckani] = useState(() => {
        try {
            return JSON.parse(localStorage.getItem('vseckani')) || [];
        } catch {
            return [];
        }
    });
    const [napakaVseck, setNapakaVseck] = useState(false);
    const [odprtId, setOdprtId] = useState(null); // id recepta, ki je odprt v oknu (null = okno je zaprto)
    // US-08-T2: hrani ciljno število porcij za prikaz preračunanih sestavin.
    const [ciljnePorcije, setCiljnePorcije] = useState(4);

    const [komentarji, setKomentarji] = useState([]);
    const [komentarBesedilo, setKomentarBesedilo] = useState('');
    const [komentarNapaka, setKomentarNapaka] = useState('');
    const [komentarjiNapaka, setKomentarjiNapaka] = useState('');
    const [obvestilo, setObvestilo] = useState(null);

    // prijava: žeton shranimo v brskalnik, da uporabnik ostane prijavljen tudi po osvežitvi strani
    const [zeton, setZeton] = useState(() => {
        try {
            return localStorage.getItem('zeton');
        } catch {
            return null;
        }
    });
    const [uporabnik, setUporabnik] = useState(null); // prijavljen uporabnik (null = gost)
    const [avtNacin, setAvtNacin] = useState(null); // 'prijava', 'registracija' ali null (okno je zaprto)
    const [avtIme, setAvtIme] = useState(''); // uporabniško ime v obrazcu
    const [avtGeslo, setAvtGeslo] = useState(''); // geslo v obrazcu
    const [avtGeslo2, setAvtGeslo2] = useState(''); // ponovljeno geslo (samo pri registraciji)
    const [avtNapaka, setAvtNapaka] = useState(''); // sporočilo o napaki v oknu za prijavo
    const [avtSporocilo, setAvtSporocilo] = useState(''); // sporočilo o uspehu (po registraciji)

    const [formData, setFormData] = useState({ //vrednosti polj v obrazcu
        ime: '',
        opis: '',
        sestavine: '',
        navodila: '',
        cas_priprave: '',
        porcije: '4', // US-08-T2: privzeto osnovno število porcij novega recepta
        kategorija: ''
    });

    // recepte ponovno preberemo, ko se spremeni stran, iskanje ali kategorija
    useEffect(() => {
        fetchRecipes();
    }, [stran, iskanje, filterKategorija]);

    useEffect(() => {
        localStorage.setItem('vseckani', JSON.stringify(vseckani));
    }, [vseckani]);

    // pozabi prijavo: izbriše žeton iz brskalnika in prijavljenega uporabnika
    const pocistiPrijavo = () => {
        localStorage.removeItem('zeton');
        delete axios.defaults.headers.common['Authorization'];
        setZeton(null);
        setUporabnik(null);
    };

    // če imamo žeton (npr. po osvežitvi strani), ga pošiljamo z vsako zahtevo in preverimo, kdo je prijavljen
    useEffect(() => {
        if (!zeton) {
            return;
        }
        axios.defaults.headers.common['Authorization'] = `Bearer ${zeton}`;
        axios.get(`${AUTH_URL}/jaz`)
            .then((response) => setUporabnik(response.data))
            .catch((error) => {
                // žeton ni več veljaven (npr. po ponovnem zagonu zaledja)
                if (error.response && error.response.status === 401) {
                    pocistiPrijavo();
                }
            });
    }, [zeton]);

    // okno z receptom zapremo s tipko Escape
    useEffect(() => {
        const handleKeyDown = (e) => {
            if (e.key === 'Escape') {
                setOdprtId(null);
                setAvtNacin(null);
            }
        };
        window.addEventListener('keydown', handleKeyDown);
        return () => window.removeEventListener('keydown', handleKeyDown);
    }, []);

    // kategorije preberemo samo enkrat, ob zagonu strani
    useEffect(() => {
        axios.get(`${API_URL}/kategorije`)
            .then((response) => setKategorije(response.data))
            .catch(() => setNapakaKategorije(true));
    }, []);

    // GET zahteva na backend (iskanje, kategorija + paginacija)
    const fetchRecipes = async () => {
        try {
            const response = await axios.get(`${API_URL}/stran`, {
                params: {
                    iskanje: iskanje,
                    kategorija: filterKategorija,
                    stran: stran,
                    velikost: VELIKOST_STRANI
                }
            });
            setRecipes(response.data.content); // recepti na tej strani
            setSkupajStrani(response.data.totalPages);
            setSkupajRecepti(response.data.totalElements);
        } catch (error) {
            console.error('Napaka pri pridobivanju receptov:', error);
        }
    };

    // najbolj všečkane recepte naložimo ločeno od paginiranega seznama
    useEffect(() => {
        axios.get(`${API_URL}/top-vseckani`)
            .then((response) => setTopRecipes(response.data))
            .catch(() => setTopError(true))
            .finally(() => setTopLoading(false));
    }, []);

    // posodobi ustrezno vrednost
    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    // ob vpisu v iskalno polje gremo nazaj na prvo stran
    const handleSearch = (e) => {
        setIskanje(e.target.value);
        setStran(0);
    };

    // ob spremembi kategorije se vrnemo na prvo stran rezultatov
    const handleCategoryFilter = (e) => {
        setFilterKategorija(e.target.value);
        setStran(0);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            // US-08-T2: pretvorimo število porcij v število, ki ga pričakuje backend.
            // Ostala številska polja pretvorimo v številski zapis za backend.
            const podatki = {
                ...formData,
                cas_priprave: Number(formData.cas_priprave) || 0,
                porcije: Number(formData.porcije)
            };

            if (editingId) {
                await axios.put(`${API_URL}/${editingId}`, podatki);
                setEditingId(null);
            } else {
                await axios.post(API_URL, podatki);
            }
            // US-08-T2: po shranjevanju ponastavimo obrazec na privzete 4 porcije.
            setFormData({ ime: '', opis: '', sestavine: '', navodila: '', cas_priprave: '', porcije: '4', kategorija: '' });

            // nov recept se mora videti, zato pri dodajanju počistimo iskanje, filter in stran
            if (!editingId && (stran !== 0 || iskanje !== '' || filterKategorija !== '')) {
                setIskanje('');
                setFilterKategorija('');
                setStran(0);
            } else {
                fetchRecipes();
            }

        } catch (error) {
            console.error('Napaka pri shranjevanju recepta:', error);
            // seja je potekla (npr. restart backenda): uporabnika odjavimo
            if (error.response && error.response.status === 401) {
                pocistiPrijavo();
            }
        }
    };

    // napolni obrazec s podatki izbranega recepta
    const handleEdit = (recipe) => {
        setEditingId(recipe.id);
        setFormData({
            ime: recipe.ime || '',
            opis: recipe.opis || '',
            sestavine: recipe.sestavine || '',
            navodila: recipe.navodila || '',
            cas_priprave: recipe.cas_priprave || '',
            porcije: String(recipe.porcije ?? 4), // US-08-T2: ohrani osnovo ali uporabi privzete 4 porcije
            // "Brez kategorije" v obrazcu pomeni, da kategorija ni izbrana
            kategorija: recipe.kategorija === 'Brez kategorije' ? '' : (recipe.kategorija || '')
        });
    };

    const osveziTop = () => {
        axios.get(`${API_URL}/top-vseckani`)
            .then((response) => setTopRecipes(response.data))
            .catch(() => setTopError(true));
    };

    const handleDelete = async (id) => {
        if (window.confirm('Res želiš izbrisati ta recept?')) {
            setObvestilo(null);
            try {
                await axios.delete(`${API_URL}/${id}`);
                setObvestilo({ vrsta: 'uspeh', besedilo: 'Recept je izbrisan.' });
                osveziTop();
                // če smo izbrisali zadnji recept na strani, gremo nazaj na prejšnjo stran
                if (recipes.length === 1 && stran > 0) {
                    setStran(stran - 1);
                } else {
                    fetchRecipes();
                }
            } catch (error) {
                console.error('Napaka pri brisanju recepta:', error);
                const status = error.response && error.response.status;
                if (status === 401) {
                    pocistiPrijavo();
                    setObvestilo({ vrsta: 'napaka', besedilo: 'Seja je potekla. Prijavi se znova.' });
                } else if (status === 403) {
                    setObvestilo({ vrsta: 'napaka', besedilo: 'Nimaš pravic za brisanje receptov.' });
                } else if (status === 404) {
                    setObvestilo({ vrsta: 'napaka', besedilo: 'Recept je že izbrisan.' });
                    fetchRecipes();
                    osveziTop();
                } else {
                    setObvestilo({ vrsta: 'napaka', besedilo: 'Recepta ni bilo mogoče izbrisati.' });
                }
            }
        }
    };

    // odpre okno za prijavo ali registracijo
    const handleOdpriAvt = (nacin) => {
        setAvtIme('');
        setAvtGeslo('');
        setAvtGeslo2('');
        setAvtNapaka('');
        setAvtSporocilo('');
        setAvtNacin(nacin);
    };

    // pošlje obrazec za prijavo ali registracijo
    const handleAvtSubmit = async (e) => {
        e.preventDefault();
        setAvtNapaka('');
        setAvtSporocilo('');

        // vnos preverimo, še preden pošljemo zahtevo
        if (avtIme.trim() === '') {
            setAvtNapaka('Uporabniško ime je obvezno.');
            return;
        }
        if (avtGeslo === '') {
            setAvtNapaka('Geslo je obvezno.');
            return;
        }
        if (avtNacin === 'registracija') {
            if (avtGeslo.length < 6) {
                setAvtNapaka('Geslo mora imeti vsaj 6 znakov.');
                return;
            }
            if (avtGeslo !== avtGeslo2) {
                setAvtNapaka('Gesli se ne ujemata.');
                return;
            }
        }

        try {
            const podatki = { uporabniskoIme: avtIme, geslo: avtGeslo };

            if (avtNacin === 'registracija') {
                await axios.post(`${AUTH_URL}/registracija`, podatki);
                // po uspešni registraciji uporabnika pošljemo na prijavo
                setAvtNacin('prijava');
                setAvtGeslo('');
                setAvtGeslo2('');
                setAvtSporocilo('Registracija je uspešna. Zdaj se lahko prijaviš.');
            } else {
                const response = await axios.post(`${AUTH_URL}/prijava`, podatki);
                localStorage.setItem('zeton', response.data.zeton);
                setZeton(response.data.zeton);
                setUporabnik({ uporabniskoIme: response.data.uporabniskoIme, vloga: response.data.vloga });
                setAvtNacin(null); // okno zapremo
            }
        } catch (error) {
            // sporočilo, ki ga pošlje zaledje (npr. napačno geslo); če ga ni, strežnik ni dosegljiv
            if (error.response && error.response.data && error.response.data.sporocilo) {
                setAvtNapaka(error.response.data.sporocilo);
            } else {
                setAvtNapaka('Strežnik ni dosegljiv. Poskusi znova.');
            }
        }
    };

    const handleOdjava = async () => {
        try {
            await axios.post(`${AUTH_URL}/odjava`);
        } catch (error) {
            console.error('Napaka pri odjavi:', error);
        }
        pocistiPrijavo(); // odjavimo se v brskalniku v vsakem primeru
    };

    const fetchKomentarji = async (id) => {
        try {
            const response = await axios.get(`${API_URL}/${id}/komentarji`);
            setKomentarji(response.data);
            setKomentarjiNapaka('');
        } catch (error) {
            setKomentarji([]);
            if (error.response && error.response.status === 404) {
                setKomentarjiNapaka('Recept ne obstaja več.');
            } else {
                setKomentarjiNapaka('Komentarjev ni mogoče naložiti.');
            }
        }
    };

    // odpre okno z receptom
    const handleOpen = (id) => {
        setOdprtId(id);
        // US-08-T2: ob odprtju nastavimo cilj na osnovno število porcij recepta.
        const recept = recipes.find((r) => r.id === id) || topRecipes.find((r) => r.id === id);
        setCiljnePorcije(recept?.porcije || 4);
        setObvestilo(null);
        setKomentarji([]);
        setKomentarBesedilo('');
        setKomentarNapaka('');
        setKomentarjiNapaka('');
        fetchKomentarji(id);
    };

    const handleKomentarSubmit = async (e) => {
        e.preventDefault();
        setKomentarNapaka('');
        const besedilo = komentarBesedilo.trim();

        if (besedilo === '') {
            setKomentarNapaka('Komentar ne sme biti prazen.');
            return;
        }
        if (besedilo.length > MAX_KOMENTAR) {
            setKomentarNapaka(`Komentar je predolg (največ ${MAX_KOMENTAR} znakov).`);
            return;
        }

        try {
            await axios.post(`${API_URL}/${odprtId}/komentarji`, { besedilo });
            setKomentarBesedilo('');
            fetchKomentarji(odprtId);
        } catch (error) {
            const status = error.response && error.response.status;
            if (status === 401) {
                pocistiPrijavo();
                setKomentarNapaka('Seja je potekla. Prijavi se znova.');
            } else if (status === 404) {
                setObvestilo({ vrsta: 'napaka', besedilo: 'Recept ne obstaja več.' });
                setOdprtId(null);
                fetchRecipes();
                osveziTop();
            } else if (status === 400 && error.response.data && error.response.data.sporocilo) {
                setKomentarNapaka(error.response.data.sporocilo);
            } else {
                setKomentarNapaka('Komentarja ni bilo mogoče shraniti.');
            }
        }
    };

    const handleKomentarPrekini = () => {
        setKomentarBesedilo('');
        setKomentarNapaka('');
    };

    const handleDeleteKomentar = async (komentarId) => {
        if (!window.confirm('Res želiš izbrisati ta komentar?')) {
            return;
        }
        try {
            await axios.delete(`${API_URL}/${odprtId}/komentarji/${komentarId}`);
            await fetchKomentarji(odprtId);
        } catch (error) {
            const status = error.response && error.response.status;
            if (status === 401) {
                pocistiPrijavo();
                setKomentarjiNapaka('Seja je potekla. Prijavi se znova.');
            } else if (status === 403) {
                setKomentarjiNapaka('Nimaš pravic za brisanje komentarjev.');
            } else if (status === 404) {
                await fetchKomentarji(odprtId);
                setKomentarjiNapaka('Komentar je že izbrisan.');
            } else {
                setKomentarjiNapaka('Komentarja ni bilo mogoče izbrisati.');
            }
        }
    };

    const handleLike = async (recipe) => {
        const jeVseckan = vseckani.includes(recipe.id);
        try {
            const response = jeVseckan
                ? await axios.delete(`${API_URL}/${recipe.id}/vseck`)
                : await axios.post(`${API_URL}/${recipe.id}/vseck`);
            setRecipes((prejsnji) => prejsnji.map((r) => (r.id === recipe.id ? response.data : r)));
            axios.get(`${API_URL}/top-vseckani`)
                .then((topResponse) => setTopRecipes(topResponse.data))
                .catch(() => setTopError(true));
            setVseckani((prejsnji) => jeVseckan ? prejsnji.filter((id) => id !== recipe.id) : [...prejsnji, recipe.id]);
            setNapakaVseck(false);
        } catch {
            setNapakaVseck(true);
        }
    };

    const handleCancelEdit = () => {
        setEditingId(null);
        setFormData({ ime: '', opis: '', sestavine: '', navodila: '', cas_priprave: '', porcije: '4', kategorija: '' });
    };

    const jeAdmin = uporabnik !== null && uporabnik.vloga === 'ADMINISTRATOR';

    // recept, ki je odprt v oknu
    const odprtRecept = recipes.find((r) => r.id === odprtId) || topRecipes.find((r) => r.id === odprtId);

    return (
        <div className="app-container">
            <header className="app-header">
                {/* prijava, registracija in odjava */}
                <div className="auth-bar">
                    {uporabnik ? (
                        <>
                            <span className="auth-user">
                                Prijavljen kot <strong>{uporabnik.uporabniskoIme}</strong> ({uporabnik.vloga === 'ADMINISTRATOR' ? 'administrator' : 'uporabnik'})
                            </span>
                            <button onClick={handleOdjava} className="btn-secondary">Odjava</button>
                        </>
                    ) : (
                        <>
                            <span className="auth-user">Nisi prijavljen (gost)</span>
                            <button onClick={() => handleOdpriAvt('prijava')} className="btn-primary">Prijava</button>
                            <button onClick={() => handleOdpriAvt('registracija')} className="btn-secondary">Registracija</button>
                        </>
                    )}
                </div>
                <h1 className="app-title">Aplikacija z recepti</h1>
            </header>

            <section className="top-recipes" aria-labelledby="top-recipes-title">
                <h2 id="top-recipes-title" className="section-title">Top 10 najbolj všečkanih receptov</h2>
                {topLoading ? (
                    <p className="empty-state">Lestvica se nalaga …</p>
                ) : topError ? (
                    <p className="warning-text" role="alert">Lestvice trenutno ni mogoče naložiti.</p>
                ) : topRecipes.length === 0 ? (
                    <p className="empty-state">Lestvica še ni na voljo.</p>
                ) : (
                    <ol className="top-recipes-list">
                        {topRecipes.map((recipe) => (
                            <li key={recipe.id} className="top-recipe-item">
                                <button type="button" className="top-recipe-link" onClick={() => handleOpen(recipe.id)}>
                                    <span>{recipe.ime}</span>
                                    <span className="top-recipe-likes">{recipe.vseckov} všečkov</span>
                                </button>
                            </li>
                        ))}
                    </ol>
                )}
            </section>

            {/* Obrazec: samo za prijavljene, gost vidi sporočilo */}
            {!uporabnik && (
                <div className="card-form">
                    <h2 className="section-title">Dodaj nov recept</h2>
                    <p className="detail-text">Za dodajanje receptov se prijavi.</p>
                </div>
            )}
            {uporabnik && (
                <div className="card-form">
                    <h2 className="section-title">{editingId ? 'Uredi recept' : 'Dodaj nov recept'}</h2>
                    <form onSubmit={handleSubmit} className="recipe-form">
                        <div className="input-group">
                            <label>Naziv jedi</label>
                            <input
                                type="text"
                                name="ime"
                                value={formData.ime}
                                onChange={handleChange}
                                required
                                maxLength={255}
                                className="form-input"
                            />
                        </div>

                        <div className="input-group">
                            <label>Opis</label>
                            <textarea
                                name="opis"
                                value={formData.opis}
                                onChange={handleChange}
                                maxLength={255}
                                className="form-textarea short-textarea"
                            />
                        </div>

                        <div className="form-row">
                            <div className="input-group flex-1">
                                <label>Sestavine</label>
                                <textarea
                                    name="sestavine"
                                    value={formData.sestavine}
                                    onChange={handleChange}
                                    placeholder="Vsako sestavino loči z vejico ali jo napiši v novo vrstico"
                                    maxLength={2000}
                                    className="form-textarea medium-textarea"
                                />
                            </div>
                            <div className="input-group flex-1">
                                <label>Postopek priprave</label>
                                <textarea
                                    name="navodila"
                                    value={formData.navodila}
                                    onChange={handleChange}
                                    maxLength={5000}
                                    className="form-textarea medium-textarea"
                                />
                            </div>
                        </div>

                        <div className="input-group">
                            <label>Čas priprave (v minutah)</label>
                            <input
                                type="number"
                                name="cas_priprave"
                                value={formData.cas_priprave}
                                onChange={handleChange}
                                className="form-input narrow-input"
                            />
                        </div>

                        {/* US-08-T2: vnos osnovnega števila porcij, shranjenega skupaj z receptom. */}
                        <div className="input-group">
                            <label htmlFor="porcije">Osnovno število porcij</label>
                            <input
                                id="porcije"
                                type="number"
                                name="porcije"
                                min="1"
                                step="1"
                                value={formData.porcije}
                                onChange={handleChange}
                                required
                                className="form-input narrow-input"
                            />
                        </div>

                        <div className="input-group">
                            <label>Kategorija</label>
                            <select
                                name="kategorija"
                                value={formData.kategorija}
                                onChange={handleChange}
                                className="form-input narrow-input"
                            >
                                <option value="">Brez kategorije</option>
                                {kategorije.map((k) => (
                                    <option key={k} value={k}>{k}</option>
                                ))}
                            </select>
                            {napakaKategorije && (
                                <span className="warning-text">
                                Kategorij ni mogoče naložiti. Recept bo shranjen brez kategorije.
                            </span>
                            )}
                        </div>

                        <div className="button-container">
                            <button type="submit" className="btn-primary">
                                {editingId ? 'Shrani spremembe' : 'Dodaj recept'}
                            </button>
                            {editingId && (
                                <button type="button" onClick={handleCancelEdit} className="btn-secondary">
                                    Prekliči
                                </button>
                            )}
                        </div>
                    </form>
                </div>
            )}

            {/* Seznam receptov */}
            <h2 className="section-title">Seznam receptov ({skupajRecepti})</h2>

            {/* Iskanje */}
            <input
                type="text"
                placeholder="Išči po imenu ali sestavinah..."
                value={iskanje}
                onChange={handleSearch}
                className="form-input search-input"
            />

            <div className="input-group category-filter">
                <label htmlFor="filter-kategorija">Filtriraj po kategoriji</label>
                <select
                    id="filter-kategorija"
                    value={filterKategorija}
                    onChange={handleCategoryFilter}
                    disabled={napakaKategorije}
                    className="form-input narrow-input"
                >
                    <option value="">Vse kategorije</option>
                    {kategorije.map((k) => (
                        <option key={k} value={k}>{k}</option>
                    ))}
                </select>
            </div>
            {napakaKategorije && (
                <p className="warning-text" role="alert">
                    Seznama kategorij ni mogoče naložiti. Filtriranje po kategoriji ni na voljo; recepte lahko še vedno pregleduješ in iščeš brez filtra.
                </p>
            )}

            {napakaVseck && (
                <p className="warning-text" role="alert">
                    Všečka ni bilo mogoče shraniti
                </p>
            )}

            {obvestilo && (
                <p className={obvestilo.vrsta === 'uspeh' ? 'success-text' : 'warning-text'} role="alert">
                    {obvestilo.besedilo}
                </p>
            )}

            {recipes.length === 0 ? (
                <p className="empty-state">
                    {filterKategorija
                        ? iskanje
                            ? 'V tej kategoriji ni receptov, ki bi ustrezali iskanju.'
                            : 'V tej kategoriji še ni receptov.'
                        : iskanje
                            ? 'Ni receptov, ki bi ustrezali iskanju.'
                            : 'Trenutno ni vnesenih receptov. Dodajte prvega zgoraj!'}
                </p>
            ) : (
                <div className="recipe-list">
                    {recipes.map((recipe) => (
                        <div key={recipe.id} className="recipe-card">
                            {/* klik na ta del kartice odpre okno s celotnim receptom */}
                            <div className="card-click" onClick={() => handleOpen(recipe.id)}>
                                <div className="card-header">
                                    <h3 className="recipe-title">{recipe.ime}</h3>
                                    <div className="card-badges">
                                        <span className="recipe-badge">{recipe.kategorija || 'Brez kategorije'}</span>
                                        {recipe.cas_priprave > 0 && (
                                            <span className="recipe-badge">{recipe.cas_priprave} min</span>
                                        )}
                                    </div>
                                </div>

                                {recipe.opis && <p className="recipe-opis">{recipe.opis}</p>}

                                <p className="card-hint">Odpri recept</p>
                            </div>

                            <div className="card-actions">
                                <button
                                    onClick={() => handleLike(recipe)}
                                    className={vseckani.includes(recipe.id) ? 'btn-like btn-like-active' : 'btn-like'}
                                >
                                    {vseckani.includes(recipe.id) ? 'Odstrani všeček' : 'Všečkaj'}
                                </button>
                                <span className="like-count">Všečkov: {recipe.vseckov || 0}</span>
                                <button onClick={() => handleEdit(recipe)} className="btn-edit">
                                    Uredi
                                </button>
                                {jeAdmin && (
                                    <button onClick={() => handleDelete(recipe.id)} className="btn-delete">
                                        Izbriši
                                    </button>
                                )}
                            </div>
                        </div>
                    ))}
                </div>
            )}

            {/* Paginacija */}
            {skupajStrani > 1 && (
                <div className="pagination">
                    <button
                        onClick={() => setStran(stran - 1)}
                        disabled={stran === 0}
                        className="btn-secondary"
                    >
                        Prejšnja
                    </button>
                    <span>Stran {stran + 1} od {skupajStrani}</span>
                    <button
                        onClick={() => setStran(stran + 1)}
                        disabled={stran + 1 >= skupajStrani}
                        className="btn-secondary"
                    >
                        Naslednja
                    </button>
                </div>
            )}

            {/* Okno s celotnim receptom */}
            {odprtRecept && (
                <div className="modal-overlay" onClick={() => setOdprtId(null)}>
                    <div className="modal" onClick={(e) => e.stopPropagation()}>
                        <button onClick={() => setOdprtId(null)} className="modal-close">
                            Zapri
                        </button>

                        <h2 className="modal-title">{odprtRecept.ime}</h2>
                        <div className="card-badges modal-badges">
                            <span className="recipe-badge">{odprtRecept.kategorija || 'Brez kategorije'}</span>
                            {odprtRecept.cas_priprave > 0 && (
                                <span className="recipe-badge">{odprtRecept.cas_priprave} min</span>
                            )}
                            <span className="recipe-badge">Všečkov: {odprtRecept.vseckov || 0}</span>
                        </div>

                        {/* US-08-T2: uporabnik spremeni cilj; prikaz sestavin se sproti preračuna. */}
                        <div className="detail-block servings-control">
                            <label htmlFor="ciljne-porcije">
                                Osnovne porcije: {odprtRecept.porcije || 4}. Preračunaj za:
                            </label>
                            <input
                                id="ciljne-porcije"
                                type="number"
                                min="1"
                                step="1"
                                value={ciljnePorcije}
                                onChange={(e) => setCiljnePorcije(e.target.value)}
                                className="form-input narrow-input"
                                aria-label="Ciljno število porcij"
                            />
                        </div>

                        {odprtRecept.opis && <p className="recipe-opis">{odprtRecept.opis}</p>}

                        {odprtRecept.sestavine && (
                            <div className="detail-block modal-block">
                                <strong>Sestavine:</strong>
                                {/* vsaka sestavina je svoja točka v seznamu */}
                                <ul className="ingredient-list">
                                    {/* US-08-T2: izvirno besedilo ostane nespremenjeno; prilagodi se le prikaz. */}
                                    {razdeliSestavine(odprtRecept.sestavine).map((sestavina, i) => (
                                        <li key={i}>{prilagodiKolicinoSestavine(
                                            sestavina,
                                            odprtRecept.porcije || 4,
                                            Number(ciljnePorcije)
                                        )}</li>
                                    ))}
                                </ul>
                            </div>
                        )}

                        {odprtRecept.navodila && (
                            <div className="detail-block modal-block">
                                <strong>Navodila:</strong>
                                <p className="detail-text">{odprtRecept.navodila}</p>
                            </div>
                        )}

                        <div className="detail-block modal-block">
                            <strong>Komentarji ({komentarji.length}):</strong>

                            {uporabnik ? (
                                <form onSubmit={handleKomentarSubmit} className="comment-form">
                                    <textarea
                                        value={komentarBesedilo}
                                        onChange={(e) => setKomentarBesedilo(e.target.value)}
                                        placeholder="Napiši komentar ..."
                                        className="form-textarea short-textarea"
                                    />
                                    <span className={komentarBesedilo.length > MAX_KOMENTAR ? 'comment-counter warning-text' : 'comment-counter'}>
                                        {komentarBesedilo.length} / {MAX_KOMENTAR}
                                    </span>
                                    {komentarNapaka && <span className="warning-text">{komentarNapaka}</span>}
                                    <div className="button-container">
                                        <button type="submit" className="btn-primary">Objavi komentar</button>
                                        <button type="button" onClick={handleKomentarPrekini} className="btn-secondary">
                                            Prekliči
                                        </button>
                                    </div>
                                </form>
                            ) : (
                                <p className="comment-empty">Za komentiranje se prijavi.</p>
                            )}

                            {komentarjiNapaka && <p className="warning-text" role="alert">{komentarjiNapaka}</p>}

                            {komentarji.length === 0 && !komentarjiNapaka ? (
                                <p className="comment-empty">Pod tem receptom še ni komentarjev.</p>
                            ) : (
                                <div className="comment-list">
                                    {komentarji.map((komentar) => (
                                        <div key={komentar.id} className="comment">
                                            <div className="comment-header">
                                                <strong>{komentar.avtor}</strong>
                                                <span className="comment-time">
                                                    {new Date(komentar.cas).toLocaleString('sl-SI', { dateStyle: 'medium', timeStyle: 'short' })}
                                                </span>
                                            </div>
                                            <p className="detail-text">{komentar.besedilo}</p>
                                            {jeAdmin && (
                                                <button onClick={() => handleDeleteKomentar(komentar.id)} className="btn-delete">
                                                    Izbriši komentar
                                                </button>
                                            )}
                                        </div>
                                    ))}
                                </div>
                            )}
                        </div>
                    </div>
                </div>
            )}

            {/* Okno za prijavo in registracijo */}
            {avtNacin && (
                <div className="modal-overlay" onClick={() => setAvtNacin(null)}>
                    <div className="modal auth-modal" onClick={(e) => e.stopPropagation()}>
                        <button onClick={() => setAvtNacin(null)} className="modal-close">
                            Zapri
                        </button>

                        <h2 className="modal-title">{avtNacin === 'prijava' ? 'Prijava' : 'Registracija'}</h2>

                        <form onSubmit={handleAvtSubmit} className="auth-form">
                            <div className="input-group">
                                <label>Uporabniško ime</label>
                                <input
                                    type="text"
                                    value={avtIme}
                                    onChange={(e) => setAvtIme(e.target.value)}
                                    maxLength={30}
                                    className="form-input"
                                />
                            </div>
                            <div className="input-group">
                                <label>Geslo</label>
                                <input
                                    type="password"
                                    value={avtGeslo}
                                    onChange={(e) => setAvtGeslo(e.target.value)}
                                    maxLength={72}
                                    className="form-input"
                                />
                            </div>
                            {avtNacin === 'registracija' && (
                                <div className="input-group">
                                    <label>Ponovi geslo</label>
                                    <input
                                        type="password"
                                        value={avtGeslo2}
                                        onChange={(e) => setAvtGeslo2(e.target.value)}
                                        maxLength={72}
                                        className="form-input"
                                    />
                                </div>
                            )}

                            {avtSporocilo && <span className="success-text">{avtSporocilo}</span>}
                            {avtNapaka && <span className="warning-text">{avtNapaka}</span>}

                            <div className="button-container">
                                <button type="submit" className="btn-primary">
                                    {avtNacin === 'prijava' ? 'Prijava' : 'Registriraj se'}
                                </button>
                                <button
                                    type="button"
                                    onClick={() => handleOdpriAvt(avtNacin === 'prijava' ? 'registracija' : 'prijava')}
                                    className="btn-secondary"
                                >
                                    {avtNacin === 'prijava' ? 'Nimam računa' : 'Že imam račun'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
}

export default App;
