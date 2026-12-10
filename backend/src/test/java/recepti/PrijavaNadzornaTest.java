package recepti;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// UNIT TESTI ZA PrijavaNadzorna: registracija, prijava in podatki o prijavljenem uporabniku
// Vsak test ima tri dele:
//   1. priprava: pripravimo podatke in povemo, kaj naj lažna baza vrne
//   2. dejanje:  pokličemo metodo, ki jo testiramo
//   3. preverjanje: z assert... preverimo, da je rezultat pravi (če ni, test odpove)
//
// @ExtendWith(MockitoExtension.class) vključi Mockito, ki ustvari lažne objekte (@Mock)
@ExtendWith(MockitoExtension.class)
class PrijavaNadzornaTest {

    // @Mock = lažni UporabnikRepository: ne dela z bazo, vrača samo to, kar mu določimo z when(...).thenReturn(...)
    @Mock
    private UporabnikRepository shrambaUporabnikov;

    private PrijavaStoritev prijavaStoritev; // prava storitev za seje (hrani žetone v pomnilniku)
    private PrijavaNadzorna nadzorna; // razred, ki ga testiramo
    private final BCryptPasswordEncoder kodirnik = new BCryptPasswordEncoder(); // za pripravo in preverjanje zgoščenih gesel

    // @BeforeEach se zažene pred VSAKIM testom, zato vsak test začne s svežimi objekti in so med seboj neodvisni
    @BeforeEach
    void priprava() {
        prijavaStoritev = new PrijavaStoritev(shrambaUporabnikov);
        nadzorna = new PrijavaNadzorna(shrambaUporabnikov, prijavaStoritev);
    }

    // pomožna metoda: uporabnik z zgoščenim geslom, kot bi bil shranjen v bazi
    private Uporabnik ustvariUporabnika(String ime, String geslo, String vloga) {
        Uporabnik uporabnik = new Uporabnik();
        uporabnik.setUporabniskoIme(ime);
        uporabnik.setGeslo(kodirnik.encode(geslo));
        uporabnik.setVloga(vloga);
        return uporabnik;
    }

    // pomožna metoda: iz odgovora prebere sporočilo o napaki
    @SuppressWarnings("unchecked")
    private String preberiSporocilo(ResponseEntity<Object> odgovor) {
        return ((Map<String, String>) odgovor.getBody()).get("sporocilo");
    }

    //registracija

    // POZITIVEN SCENARIJ: pravilen vnos, uporabnik se shrani
    // @Test pove JUnit-u, da je ta metoda test; @DisplayName je berljivo ime, ki se izpiše v rezultatih
    @Test
    @DisplayName("Registracija: veljaven vnos shrani uporabnika z zgoščenim geslom in vlogo UPORABNIK")
    void registracija_veljavenVnos_shraniUporabnika() {
        // priprava: lažna baza reče, da ime "ana" še ne obstaja
        when(shrambaUporabnikov.existsByUporabniskoIme("ana")).thenReturn(false);

        // dejanje: ime vpišemo z velikimi črkami in presledki, pričakujemo, da se shrani kot "ana"
        ResponseEntity<Object> odgovor = nadzorna.registracija(new PrijavaZahteva("  Ana ", "geslo123"));

        // preverjanje: odgovor je 200 OK
        assertEquals(HttpStatus.OK, odgovor.getStatusCode());

        // ArgumentCaptor "ujame" objekt, ki ga je kontroler poslal v save(), da lahko pregledamo njegova polja
        ArgumentCaptor<Uporabnik> shranjen = ArgumentCaptor.forClass(Uporabnik.class);
        verify(shrambaUporabnikov).save(shranjen.capture()); // verify = preveri, da je bil save poklican natanko enkrat
        assertEquals("ana", shranjen.getValue().getUporabniskoIme());
        assertEquals("UPORABNIK", shranjen.getValue().getVloga());
        assertNotEquals("geslo123", shranjen.getValue().getGeslo()); // gesla ne shranimo v čistopisu
        assertTrue(kodirnik.matches("geslo123", shranjen.getValue().getGeslo())); // a hash ustreza geslu
    }

    // NEGATIVEN SCENARIJ: ime je že zasedeno
    @Test
    @DisplayName("Registracija: zasedeno uporabniško ime vrne 409 in uporabnika ne shrani")
    void registracija_zasedenoIme_vrne409() {
        // priprava: lažna baza reče, da ime "ana" že obstaja
        when(shrambaUporabnikov.existsByUporabniskoIme("ana")).thenReturn(true);

        ResponseEntity<Object> odgovor = nadzorna.registracija(new PrijavaZahteva("ana", "geslo123"));

        assertEquals(HttpStatus.CONFLICT, odgovor.getStatusCode());
        assertEquals("To uporabniško ime je že zasedeno.", preberiSporocilo(odgovor));
        // never() = save() se ni smel poklicati, torej novega računa ni
        verify(shrambaUporabnikov, never()).save(any());
    }

    // NEGATIVEN SCENARIJ: prekratko geslo
    // @ParameterizedTest = isti test se zažene večkrat, vsakič z drugo vrednostjo iz @ValueSource
    // (tukaj trikrat: z "", "abc" in "12345"); vrednost pride v parameter geslo, {0} je v imenu testa
    @ParameterizedTest(name = "geslo \"{0}\" je prekratko")
    @ValueSource(strings = {"", "abc", "12345"})
    @DisplayName("Registracija: prekratko geslo vrne 400")
    void registracija_prekratkoGeslo_vrne400(String geslo) {
        ResponseEntity<Object> odgovor = nadzorna.registracija(new PrijavaZahteva("ana", geslo));

        assertEquals(HttpStatus.BAD_REQUEST, odgovor.getStatusCode());
        assertEquals("Geslo mora imeti vsaj 6 znakov.", preberiSporocilo(odgovor));
        verify(shrambaUporabnikov, never()).save(any());
    }

    // NEGATIVEN SCENARIJ: predolgo geslo
    // ta test je odkril napako: prej je bilo za predolgo geslo izpisano sporočilo o "vsaj 6 znakih"
    @Test
    @DisplayName("Registracija: predolgo geslo (nad 72 znakov) vrne 400 s pravilnim sporočilom")
    void registracija_predolgoGeslo_vrne400() {
        String predolgo = "a".repeat(73); // 73 znakov: BCrypt upošteva največ 72

        ResponseEntity<Object> odgovor = nadzorna.registracija(new PrijavaZahteva("ana", predolgo));

        assertEquals(HttpStatus.BAD_REQUEST, odgovor.getStatusCode());
        assertEquals("Geslo ne sme imeti več kot 72 znakov.", preberiSporocilo(odgovor));
        verify(shrambaUporabnikov, never()).save(any());
    }

    //prijava

    // POZITIVEN SCENARIJ: pravilno ime in geslo
    @Test
    @DisplayName("Prijava: pravilno ime in geslo vrneta žeton, s katerim je uporabnik prijavljen")
    void prijava_pravilniPodatki_vrneZeton() {
        // priprava: v "bazi" je uporabnik ana z zgoščenim geslom "geslo123"
        Uporabnik ana = ustvariUporabnika("ana", "geslo123", "UPORABNIK");
        when(shrambaUporabnikov.findByUporabniskoIme("ana")).thenReturn(ana);

        // dejanje: ime vpišemo z veliko začetnico, ker kontroler imena pretvori v male črke
        ResponseEntity<Object> odgovor = nadzorna.prijava(new PrijavaZahteva("Ana", "geslo123"));

        // preverjanje: odgovor 200, v telesu so žeton, ime in vloga
        assertEquals(HttpStatus.OK, odgovor.getStatusCode());
        PrijavaOdgovor telo = (PrijavaOdgovor) odgovor.getBody();
        assertNotNull(telo); // assertNotNull = vrednost ni null
        assertFalse(telo.zeton().isBlank()); // žeton ni prazen
        assertEquals("ana", telo.uporabniskoIme());
        assertEquals("UPORABNIK", telo.vloga());
        // z dobljenim žetonom storitev najde prijavljenega uporabnika (assertSame = isti objekt, ne samo enak)
        assertSame(ana, prijavaStoritev.najdiPrijavljenega("Bearer " + telo.zeton()));
    }

    // NEGATIVEN SCENARIJ: uporabnik obstaja, geslo pa je napačno
    @Test
    @DisplayName("Prijava: napačno geslo vrne 401 in ne ustvari seje")
    void prijava_napacnoGeslo_vrne401() {
        // priprava: uporabnik ana ima geslo "geslo123", mi pa bomo poslali "napacno"
        when(shrambaUporabnikov.findByUporabniskoIme("ana"))
                .thenReturn(ustvariUporabnika("ana", "geslo123", "UPORABNIK"));

        ResponseEntity<Object> odgovor = nadzorna.prijava(new PrijavaZahteva("ana", "napacno"));

        assertEquals(HttpStatus.UNAUTHORIZED, odgovor.getStatusCode());
        assertEquals("Napačno uporabniško ime ali geslo.", preberiSporocilo(odgovor));
    }

    //podatki o prijavljenem uporabniku

    // NEGATIVEN SCENARIJ: gost (brez žetona) vpraša, kdo je prijavljen
    @Test
    @DisplayName("Podatki o prijavljenem uporabniku: gost brez žetona dobi 401")
    void jaz_gost_vrne401() {
        // dejanje: glave Authorization sploh ni (null), zato nihče ni prijavljen
        ResponseEntity<Object> odgovor = nadzorna.jaz(null);

        assertEquals(HttpStatus.UNAUTHORIZED, odgovor.getStatusCode());
        assertEquals("Nisi prijavljen.", preberiSporocilo(odgovor));
    }
}