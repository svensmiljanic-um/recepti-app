package recepti;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

// UNIT TESTI ZA PrijavaStoritev: ustvarjanje, preverjanje in konec sej (žetonov)
//
// Storitev hrani seje (žeton -> uporabniško ime) v pomnilniku, uporabnika pa poišče v bazi.
// Bazo nadomestimo z lažnim (mock) UporabnikRepository, zato testi ne potrebujejo PostgreSQL.
// Vsak test ima tri dele: priprava, dejanje (klic metode) in preverjanje (assert...).
@ExtendWith(MockitoExtension.class) // vključi Mockito, ki ustvari lažne objekte
class PrijavaStoritevTest {

    @Mock // lažni UporabnikRepository: vrača samo to, kar določimo z when(...).thenReturn(...)
    private UporabnikRepository shrambaUporabnikov;

    private PrijavaStoritev storitev; // razred, ki ga testiramo
    private Uporabnik ana; // preizkusni uporabnik

    // @BeforeEach se zažene pred VSAKIM testom, zato vsak test začne s svežo storitvijo in so testi med seboj neodvisni
    @BeforeEach
    void priprava() {
        storitev = new PrijavaStoritev(shrambaUporabnikov);
        ana = new Uporabnik();
        ana.setUporabniskoIme("ana");
        ana.setVloga("UPORABNIK");
    }

    // POZITIVEN SCENARIJ: žeton, ki ga dobimo ob prijavi, najde pravega uporabnika
    // @Test pove JUnit-u, da je ta metoda test; @DisplayName je berljivo ime, ki se izpiše v rezultatih
    @Test
    @DisplayName("Ustvarjena seja vrne žeton, s katerim najdemo prijavljenega uporabnika")
    void ustvariSejo_veljavenZeton_najdeUporabnika() {
        // priprava: lažna baza vrne uporabnika ana, ko jo vprašamo po imenu "ana"
        when(shrambaUporabnikov.findByUporabniskoIme("ana")).thenReturn(ana);

        // dejanje: ustvarimo sejo in z žetonom (glava je oblike "Bearer <žeton>") poiščemo uporabnika
        String zeton = storitev.ustvariSejo("ana");
        Uporabnik najden = storitev.najdiPrijavljenega("Bearer " + zeton);

        // preverjanje: žeton obstaja in ni prazen, najden je isti uporabnik (assertSame = isti objekt)
        assertNotNull(zeton);
        assertFalse(zeton.isBlank());
        assertSame(ana, najden);
    }

    // NEGATIVEN SCENARIJ: po odjavi žeton ne velja več
    @Test
    @DisplayName("Po koncu seje žeton ne velja več")
    void koncajSejo_zetonNeVeljaVec() {
        String zeton = storitev.ustvariSejo("ana"); // priprava: uporabnik je prijavljen

        storitev.koncajSejo("Bearer " + zeton); // dejanje: odjava

        // preverjanje: assertNull = rezultat je null, torej uporabnik ni več prijavljen
        assertNull(storitev.najdiPrijavljenega("Bearer " + zeton));
    }

    // NEGATIVEN SCENARIJ: glava Authorization je manjkajoča ali napačna
    @Test
    @DisplayName("Manjkajoča ali napačna glava Authorization ne vrne uporabnika")
    void najdiPrijavljenega_napacnaGlava_vrneNull() {
        String zeton = storitev.ustvariSejo("ana"); // pravi žeton, ki pa ga bomo poslali v napačni obliki

        assertNull(storitev.najdiPrijavljenega(null));              // glave sploh ni
        assertNull(storitev.najdiPrijavljenega(""));                // prazna glava
        assertNull(storitev.najdiPrijavljenega(zeton));             // manjka predpona "Bearer "
        assertNull(storitev.najdiPrijavljenega("Basic " + zeton));  // napačna vrsta glave
    }

}