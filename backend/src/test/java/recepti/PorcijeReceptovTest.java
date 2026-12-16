package recepti;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PorcijeReceptovTest {

    @Mock
    private ReceptiRepository shrambaReceptov;

    @Mock
    private KomentarRepository shrambaKomentarjev;

    @Mock
    private UporabnikRepository shrambaUporabnikov;

    private PrijavaStoritev prijavaStoritev;
    private ReceptiNadzorna nadzorna;

    @BeforeEach
    void priprava() {
        prijavaStoritev = new PrijavaStoritev(shrambaUporabnikov);
        nadzorna = new ReceptiNadzorna(shrambaReceptov, prijavaStoritev, shrambaKomentarjev);
    }

    private String prijavi(String ime) {
        Uporabnik uporabnik = new Uporabnik();
        uporabnik.setUporabniskoIme(ime);
        uporabnik.setVloga("UPORABNIK");
        when(shrambaUporabnikov.findByUporabniskoIme(ime)).thenReturn(uporabnik);
        return "Bearer " + prijavaStoritev.ustvariSejo(ime);
    }

    private Recepti recept(Integer porcije) {
        Recepti recept = new Recepti();
        recept.setIme("Palačinke");
        recept.setSestavine("200 g moke");
        recept.setPorcije(porcije);
        return recept;
    }

    @Test
    @DisplayName("Dodajanje recepta z veljavnim številom porcij shrani recept z istim številom (200)")
    void dodajRecept_veljavnePorcije_shraniRecept() {
        String glava = prijavi("ana");
        when(shrambaReceptov.save(any(Recepti.class))).thenAnswer(klic -> klic.getArgument(0));

        ResponseEntity<Recepti> odgovor = nadzorna.dodajRecept(glava, recept(6));

        assertEquals(HttpStatus.OK, odgovor.getStatusCode());
        ArgumentCaptor<Recepti> zajeti = ArgumentCaptor.forClass(Recepti.class);
        verify(shrambaReceptov).save(zajeti.capture());
        assertEquals(6, zajeti.getValue().getPorcije());
    }

    @Test
    @DisplayName("Dodajanje recepta s številom porcij 0 vrne 400 in se ne shrani")
    void dodajRecept_nicPorcij_vrne400() {
        String glava = prijavi("ana");

        ResponseEntity<Recepti> odgovor = nadzorna.dodajRecept(glava, recept(0));

        assertEquals(HttpStatus.BAD_REQUEST, odgovor.getStatusCode());
        verify(shrambaReceptov, never()).save(any(Recepti.class));
    }

    @Test
    @DisplayName("Recept brez shranjenega števila porcij se obravnava kot recept za 4 porcije")
    void dodajRecept_brezPorcij_veljaKot4() {
        String glava = prijavi("ana");
        when(shrambaReceptov.save(any(Recepti.class))).thenAnswer(klic -> klic.getArgument(0));

        ResponseEntity<Recepti> odgovor = nadzorna.dodajRecept(glava, recept(null));

        assertEquals(HttpStatus.OK, odgovor.getStatusCode());
        assertEquals(4, odgovor.getBody().getPorcije());
    }

    @Test
    @DisplayName("Posodobitev recepta z neveljavnim številom porcij vrne 400 in recept ostane nespremenjen")
    void posodobiRecept_neveljavnePorcije_vrne400InNeSpremeni() {
        Recepti obstojeci = recept(4);
        when(shrambaReceptov.findById(1L)).thenReturn(Optional.of(obstojeci));

        ResponseEntity<Recepti> odgovor = nadzorna.posodobiRecept(1L, recept(0));

        assertEquals(HttpStatus.BAD_REQUEST, odgovor.getStatusCode());
        assertEquals(4, obstojeci.getPorcije());
        verify(shrambaReceptov, never()).save(any(Recepti.class));
    }
}
