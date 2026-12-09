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

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// unit testi za US-06 (komentiranje receptov) in US-07 (brisanje komentarjev)
// bazo nadomestimo z lažnima repozitorijema (@Mock), zato testi ne potrebujejo PostgreSQL ali Springa
@ExtendWith(MockitoExtension.class)
class KomentarNadzornaTest {

    @Mock
    private KomentarRepository shrambaKomentarjev; // lažna baza komentarjev

    @Mock
    private ReceptiRepository shrambaReceptov; // lažna baza receptov

    @Mock
    private UporabnikRepository shrambaUporabnikov; // lažna baza uporabnikov

    private PrijavaStoritev prijavaStoritev;
    private KomentarNadzorna nadzorna;

    // pred vsakim testom ustvarimo novo nadzorno in prijavno storitev, da so testi med seboj neodvisni
    @BeforeEach
    void priprava() {
        prijavaStoritev = new PrijavaStoritev(shrambaUporabnikov);
        nadzorna = new KomentarNadzorna(shrambaKomentarjev, shrambaReceptov, prijavaStoritev);
    }

    // pripomoček: "prijavi" uporabnika z dano vlogo in vrne glavo Authorization, kot jo pošlje obličje
    private String prijavi(String ime, String vloga) {
        Uporabnik uporabnik = new Uporabnik();
        uporabnik.setUporabniskoIme(ime);
        uporabnik.setVloga(vloga);
        when(shrambaUporabnikov.findByUporabniskoIme(ime)).thenReturn(uporabnik);
        return "Bearer " + prijavaStoritev.ustvariSejo(ime);
    }

    // pripomoček: iz telesa odgovora prebere sporočilo o napaki
    private String sporocilo(ResponseEntity<Object> odgovor) {
        return (String) ((Map<?, ?>) odgovor.getBody()).get("sporocilo");
    }

    @Test
    @DisplayName("Prijavljen uporabnik doda komentar: avtor je prijavljeni uporabnik, besedilo je brez presledkov na robovih")
    void dodajKomentar_prijavljenUporabnik_shraniKomentarZAvtorjem() {
        String glava = prijavi("ana", "UPORABNIK");
        when(shrambaReceptov.existsById(7L)).thenReturn(true);
        when(shrambaKomentarjev.save(any(Komentar.class))).thenAnswer(klic -> klic.getArgument(0));

        ResponseEntity<Object> odgovor = nadzorna.dodajKomentar(7L, glava, new KomentarZahteva("  Odlično!  "));

        assertEquals(HttpStatus.OK, odgovor.getStatusCode());
        ArgumentCaptor<Komentar> zajeti = ArgumentCaptor.forClass(Komentar.class);
        verify(shrambaKomentarjev).save(zajeti.capture());
        assertEquals("ana", zajeti.getValue().getAvtor());
        assertEquals("Odlično!", zajeti.getValue().getBesedilo());
        assertEquals(7L, zajeti.getValue().getReceptId());
        assertNotNull(zajeti.getValue().getCas());
    }

    @Test
    @DisplayName("Gost (brez prijave) ne more dodati komentarja, odgovor je 401 in nič se ne shrani")
    void dodajKomentar_gost_vrne401() {
        ResponseEntity<Object> odgovor = nadzorna.dodajKomentar(7L, null, new KomentarZahteva("Odlično!"));

        assertEquals(HttpStatus.UNAUTHORIZED, odgovor.getStatusCode());
        verifyNoInteractions(shrambaKomentarjev);
    }

    @Test
    @DisplayName("Komentar k receptu, ki ne obstaja, vrne 404")
    void dodajKomentar_receptNeObstaja_vrne404() {
        String glava = prijavi("ana", "UPORABNIK");
        when(shrambaReceptov.existsById(99L)).thenReturn(false);

        ResponseEntity<Object> odgovor = nadzorna.dodajKomentar(99L, glava, new KomentarZahteva("Odlično!"));

        assertEquals(HttpStatus.NOT_FOUND, odgovor.getStatusCode());
        verify(shrambaKomentarjev, never()).save(any(Komentar.class));
    }

    // isti test se izvede trikrat, za prazen niz, same presledke in samo prelom vrstice
    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\n"})
    @DisplayName("Prazen komentar (tudi samo presledki) vrne 400")
    void dodajKomentar_prazenKomentar_vrne400(String besedilo) {
        String glava = prijavi("ana", "UPORABNIK");
        when(shrambaReceptov.existsById(7L)).thenReturn(true);

        ResponseEntity<Object> odgovor = nadzorna.dodajKomentar(7L, glava, new KomentarZahteva(besedilo));

        assertEquals(HttpStatus.BAD_REQUEST, odgovor.getStatusCode());
        assertEquals("Komentar ne sme biti prazen.", sporocilo(odgovor));
        verify(shrambaKomentarjev, never()).save(any(Komentar.class));
    }

    @Test
    @DisplayName("Mejni primer: komentar s 500 znaki je dovoljen, s 501 znaki vrne 400")
    void dodajKomentar_mejaDolzine_500Sprejme501Zavrne() {
        String glava = prijavi("ana", "UPORABNIK");
        when(shrambaReceptov.existsById(7L)).thenReturn(true);
        when(shrambaKomentarjev.save(any(Komentar.class))).thenAnswer(klic -> klic.getArgument(0));

        ResponseEntity<Object> petsto = nadzorna.dodajKomentar(7L, glava, new KomentarZahteva("a".repeat(500)));
        ResponseEntity<Object> petstoEna = nadzorna.dodajKomentar(7L, glava, new KomentarZahteva("a".repeat(501)));

        assertEquals(HttpStatus.OK, petsto.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, petstoEna.getStatusCode());
        assertEquals("Komentar je predolg (največ 500 znakov).", sporocilo(petstoEna));
    }

    @Test
    @DisplayName("Administrator izbriše komentar, odgovor je 204")
    void izbrisiKomentar_administrator_izbrise204() {
        String glava = prijavi("admin", "ADMINISTRATOR");
        Komentar komentar = new Komentar();
        komentar.setReceptId(7L);
        when(shrambaKomentarjev.findById(3L)).thenReturn(Optional.of(komentar));

        ResponseEntity<Object> odgovor = nadzorna.izbrisiKomentar(7L, 3L, glava);

        assertEquals(HttpStatus.NO_CONTENT, odgovor.getStatusCode());
        verify(shrambaKomentarjev).delete(komentar);
    }

    @Test
    @DisplayName("Navaden uporabnik ne sme brisati komentarjev, odgovor je 403 in komentar ostane")
    void izbrisiKomentar_navadenUporabnik_vrne403() {
        String glava = prijavi("ana", "UPORABNIK");

        ResponseEntity<Object> odgovor = nadzorna.izbrisiKomentar(7L, 3L, glava);

        assertEquals(HttpStatus.FORBIDDEN, odgovor.getStatusCode());
        verifyNoInteractions(shrambaKomentarjev);
    }

    @Test
    @DisplayName("Komentar, ki pripada drugemu receptu, se ne izbriše (404)")
    void izbrisiKomentar_komentarDrugegaRecepta_vrne404() {
        String glava = prijavi("admin", "ADMINISTRATOR");
        Komentar komentar = new Komentar();
        komentar.setReceptId(8L);
        when(shrambaKomentarjev.findById(3L)).thenReturn(Optional.of(komentar));

        ResponseEntity<Object> odgovor = nadzorna.izbrisiKomentar(7L, 3L, glava);

        assertEquals(HttpStatus.NOT_FOUND, odgovor.getStatusCode());
        verify(shrambaKomentarjev, never()).delete(any(Komentar.class));
    }

    @Test
    @DisplayName("Seznam komentarjev recepta se vrne nespremenjen, za neobstoječ recept pa 404")
    void pridobiKomentarje_obstojecInNeobstojecRecept() {
        List<Komentar> komentarji = List.of(new Komentar(), new Komentar());
        when(shrambaReceptov.existsById(7L)).thenReturn(true);
        when(shrambaReceptov.existsById(99L)).thenReturn(false);
        when(shrambaKomentarjev.findByReceptIdOrderByCasDescIdDesc(7L)).thenReturn(komentarji);

        ResponseEntity<Object> obstaja = nadzorna.pridobiKomentarje(7L);
        ResponseEntity<Object> neObstaja = nadzorna.pridobiKomentarje(99L);

        assertEquals(HttpStatus.OK, obstaja.getStatusCode());
        assertSame(komentarji, obstaja.getBody());
        assertEquals(HttpStatus.NOT_FOUND, neObstaja.getStatusCode());
    }
}
