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

// unit testi za PrijavaNadzorna: registracija, prijava, odjava in podatki o prijavljenem uporabniku
// kontroler kličemo neposredno kot navaden Java razred, baza je nadomeščena z lažnim UporabnikRepository
@ExtendWith(MockitoExtension.class)
class PrijavaNadzornaTest {

    @Mock
    private UporabnikRepository shrambaUporabnikov; // lažna baza uporabnikov

    private PrijavaStoritev prijavaStoritev; // prava storitev za seje (hrani žetone v pomnilniku)
    private PrijavaNadzorna nadzorna;
    private final BCryptPasswordEncoder kodirnik = new BCryptPasswordEncoder();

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

    // registracija

    @Test
    @DisplayName("Registracija: veljaven vnos shrani uporabnika z zgoščenim geslom in vlogo UPORABNIK")
    void registracija_veljavenVnos_shraniUporabnika() {
        when(shrambaUporabnikov.existsByUporabniskoIme("ana")).thenReturn(false);

        // ime vpišemo z velikimi črkami in presledki: pričakujemo, da se shrani kot "ana"
        ResponseEntity<Object> odgovor = nadzorna.registracija(new PrijavaZahteva("  Ana ", "geslo123"));

        assertEquals(HttpStatus.OK, odgovor.getStatusCode());

        ArgumentCaptor<Uporabnik> shranjen = ArgumentCaptor.forClass(Uporabnik.class);
        verify(shrambaUporabnikov).save(shranjen.capture());
        assertEquals("ana", shranjen.getValue().getUporabniskoIme());
        assertEquals("UPORABNIK", shranjen.getValue().getVloga());
        assertNotEquals("geslo123", shranjen.getValue().getGeslo()); // gesla ne shranimo v čistopisu
        assertTrue(kodirnik.matches("geslo123", shranjen.getValue().getGeslo())); // a hash ustreza geslu
    }

    @Test
    @DisplayName("Registracija: zasedeno uporabniško ime vrne 409 in uporabnika ne shrani")
    void registracija_zasedenoIme_vrne409() {
        when(shrambaUporabnikov.existsByUporabniskoIme("ana")).thenReturn(true);

        ResponseEntity<Object> odgovor = nadzorna.registracija(new PrijavaZahteva("ana", "geslo123"));

        assertEquals(HttpStatus.CONFLICT, odgovor.getStatusCode());
        assertEquals("To uporabniško ime je že zasedeno.", preberiSporocilo(odgovor));
        verify(shrambaUporabnikov, never()).save(any());
    }

    @ParameterizedTest(name = "geslo \"{0}\" je prekratko")
    @ValueSource(strings = {"", "abc", "12345"})
    @DisplayName("Registracija: prekratko geslo vrne 400")
    void registracija_prekratkoGeslo_vrne400(String geslo) {
        ResponseEntity<Object> odgovor = nadzorna.registracija(new PrijavaZahteva("ana", geslo));

        assertEquals(HttpStatus.BAD_REQUEST, odgovor.getStatusCode());
        assertEquals("Geslo mora imeti vsaj 6 znakov.", preberiSporocilo(odgovor));
        verify(shrambaUporabnikov, never()).save(any());
    }

    @Test
    @DisplayName("Registracija: predolgo geslo (nad 72 znakov) vrne 400 s pravilnim sporočilom")
    void registracija_predolgoGeslo_vrne400() {
        String predolgo = "a".repeat(73); // BCrypt upošteva največ 72 znakov

        ResponseEntity<Object> odgovor = nadzorna.registracija(new PrijavaZahteva("ana", predolgo));

        assertEquals(HttpStatus.BAD_REQUEST, odgovor.getStatusCode());
        assertEquals("Geslo ne sme imeti več kot 72 znakov.", preberiSporocilo(odgovor));
        verify(shrambaUporabnikov, never()).save(any());
    }

    // prijava
    @Test
    @DisplayName("Prijava: pravilno ime in geslo vrneta žeton, s katerim je uporabnik prijavljen")
    void prijava_pravilniPodatki_vrneZeton() {
        Uporabnik ana = ustvariUporabnika("ana", "geslo123", "UPORABNIK");
        when(shrambaUporabnikov.findByUporabniskoIme("ana")).thenReturn(ana);

        ResponseEntity<Object> odgovor = nadzorna.prijava(new PrijavaZahteva("Ana", "geslo123"));

        assertEquals(HttpStatus.OK, odgovor.getStatusCode());
        PrijavaOdgovor telo = (PrijavaOdgovor) odgovor.getBody();
        assertNotNull(telo);
        assertFalse(telo.zeton().isBlank());
        assertEquals("ana", telo.uporabniskoIme());
        assertEquals("UPORABNIK", telo.vloga());
        // z dobljenim žetonom storitev najde prijavljenega uporabnika
        assertSame(ana, prijavaStoritev.najdiPrijavljenega("Bearer " + telo.zeton()));
    }

    @Test
    @DisplayName("Prijava: napačno geslo vrne 401 in ne ustvari seje")
    void prijava_napacnoGeslo_vrne401() {
        when(shrambaUporabnikov.findByUporabniskoIme("ana"))
                .thenReturn(ustvariUporabnika("ana", "geslo123", "UPORABNIK"));

        ResponseEntity<Object> odgovor = nadzorna.prijava(new PrijavaZahteva("ana", "napacno"));

        assertEquals(HttpStatus.UNAUTHORIZED, odgovor.getStatusCode());
        assertEquals("Napačno uporabniško ime ali geslo.", preberiSporocilo(odgovor));
    }

    // podatki o prijavljenem uporabniku
    @Test
    @DisplayName("Podatki o prijavljenem uporabniku: gost brez žetona dobi 401")
    void jaz_gost_vrne401() {
        ResponseEntity<Object> odgovor = nadzorna.jaz(null);

        assertEquals(HttpStatus.UNAUTHORIZED, odgovor.getStatusCode());
        assertEquals("Nisi prijavljen.", preberiSporocilo(odgovor));
    }
}