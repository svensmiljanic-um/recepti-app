package recepti;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

// unit testi za PrijavaStoritev: ustvarjanje in preverjanje sej (žetonov)
// baza je nadomeščena z lažnim (mock) UporabnikRepository, zato testi ne potrebujejo PostgreSQL
@ExtendWith(MockitoExtension.class)
class PrijavaStoritevTest {

    @Mock
    private UporabnikRepository shrambaUporabnikov; // lažna baza uporabnikov

    private PrijavaStoritev storitev;
    private Uporabnik ana;

    // pred vsakim testom ustvarimo novo storitev, da so testi med seboj neodvisni
    @BeforeEach
    void priprava() {
        storitev = new PrijavaStoritev(shrambaUporabnikov);
        ana = new Uporabnik();
        ana.setUporabniskoIme("ana");
        ana.setVloga("UPORABNIK");
    }

    @Test
    @DisplayName("Ustvarjena seja vrne žeton, s katerim najdemo prijavljenega uporabnika")
    void ustvariSejo_veljavenZeton_najdeUporabnika() {
        when(shrambaUporabnikov.findByUporabniskoIme("ana")).thenReturn(ana);

        String zeton = storitev.ustvariSejo("ana");
        Uporabnik najden = storitev.najdiPrijavljenega("Bearer " + zeton);

        assertNotNull(zeton);
        assertFalse(zeton.isBlank());
        assertSame(ana, najden);
    }

    @Test
    @DisplayName("Po koncu seje žeton ne velja več")
    void koncajSejo_zetonNeVeljaVec() {
        String zeton = storitev.ustvariSejo("ana");

        storitev.koncajSejo("Bearer " + zeton);

        assertNull(storitev.najdiPrijavljenega("Bearer " + zeton));
    }

    @Test
    @DisplayName("Manjkajoča ali napačna glava Authorization ne vrne uporabnika")
    void najdiPrijavljenega_napacnaGlava_vrneNull() {
        String zeton = storitev.ustvariSejo("ana");

        assertNull(storitev.najdiPrijavljenega(null));              // glave sploh ni
        assertNull(storitev.najdiPrijavljenega(""));                // prazna glava
        assertNull(storitev.najdiPrijavljenega(zeton));             // manjka predpona "Bearer "
        assertNull(storitev.najdiPrijavljenega("Basic " + zeton));  // napačna vrsta glave
    }

}