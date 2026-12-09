package recepti;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// unit testi za US-07: brisanje receptov (samo administrator, skupaj z njegovimi komentarji)
// bazo nadomestimo z lažnimi repozitoriji (@Mock), zato testi ne potrebujejo PostgreSQL ali Springa
@ExtendWith(MockitoExtension.class)
class BrisanjeReceptaTest {

    @Mock
    private ReceptiRepository shrambaReceptov; // lažna baza receptov

    @Mock
    private KomentarRepository shrambaKomentarjev; // lažna baza komentarjev

    @Mock
    private UporabnikRepository shrambaUporabnikov; // lažna baza uporabnikov

    private PrijavaStoritev prijavaStoritev;
    private ReceptiNadzorna nadzorna;

    // pred vsakim testom ustvarimo novo nadzorno in prijavno storitev, da so testi med seboj neodvisni
    @BeforeEach
    void priprava() {
        prijavaStoritev = new PrijavaStoritev(shrambaUporabnikov);
        nadzorna = new ReceptiNadzorna(shrambaReceptov, prijavaStoritev, shrambaKomentarjev);
    }

    // pripomoček: "prijavi" uporabnika z dano vlogo in vrne glavo Authorization, kot jo pošlje obličje
    private String prijavi(String ime, String vloga) {
        Uporabnik uporabnik = new Uporabnik();
        uporabnik.setUporabniskoIme(ime);
        uporabnik.setVloga(vloga);
        when(shrambaUporabnikov.findByUporabniskoIme(ime)).thenReturn(uporabnik);
        return "Bearer " + prijavaStoritev.ustvariSejo(ime);
    }

    @Test
    @DisplayName("Administrator izbriše recept: najprej se izbrišejo komentarji, nato recept (204)")
    void izbrisiRecept_administrator_izbriseKomentarjeInRecept() {
        String glava = prijavi("admin", "ADMINISTRATOR");
        when(shrambaReceptov.existsById(5L)).thenReturn(true);

        ResponseEntity<Void> odgovor = nadzorna.izbrisiRecept(5L, glava);

        assertEquals(HttpStatus.NO_CONTENT, odgovor.getStatusCode());
        InOrder vrstniRed = inOrder(shrambaKomentarjev, shrambaReceptov);
        vrstniRed.verify(shrambaKomentarjev).deleteByReceptId(5L);
        vrstniRed.verify(shrambaReceptov).deleteById(5L);
    }

    @Test
    @DisplayName("Navaden uporabnik ne sme brisati receptov, odgovor je 403 in nič se ne izbriše")
    void izbrisiRecept_navadenUporabnik_vrne403() {
        String glava = prijavi("ana", "UPORABNIK");

        ResponseEntity<Void> odgovor = nadzorna.izbrisiRecept(5L, glava);

        assertEquals(HttpStatus.FORBIDDEN, odgovor.getStatusCode());
        verifyNoInteractions(shrambaKomentarjev);
        verify(shrambaReceptov, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Gost (brez prijave) ne sme brisati receptov, odgovor je 401")
    void izbrisiRecept_gost_vrne401() {
        ResponseEntity<Void> odgovor = nadzorna.izbrisiRecept(5L, null);

        assertEquals(HttpStatus.UNAUTHORIZED, odgovor.getStatusCode());
        verifyNoInteractions(shrambaKomentarjev);
        verify(shrambaReceptov, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Administrator, ki briše recept, ki ne obstaja, dobi 404 in nič se ne izbriše")
    void izbrisiRecept_receptNeObstaja_vrne404() {
        String glava = prijavi("admin", "ADMINISTRATOR");
        when(shrambaReceptov.existsById(99L)).thenReturn(false);

        ResponseEntity<Void> odgovor = nadzorna.izbrisiRecept(99L, glava);

        assertEquals(HttpStatus.NOT_FOUND, odgovor.getStatusCode());
        verifyNoInteractions(shrambaKomentarjev);
        verify(shrambaReceptov, never()).deleteById(anyLong());
    }
}
