package recepti;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.data.domain.PageRequest.of;

// Enotski testi za US-05: preverjajo odziv lestvice na rezultate ponarejenega repozitorija.
@ExtendWith(MockitoExtension.class)
class LestvicaVseckanihReceptovTest {

    // Z njim določimo testni seznam in preverimo, kakšno omejitev je zahtevala nadzorna metoda.
    @Mock
    private ReceptiRepository shrambaReceptov;

    // Potreben je za sestavo storitve, ki jo zahteva konstruktor nadzornega razreda.
    @Mock
    private UporabnikRepository shrambaUporabnikov;

    // Potreben je konstruktorju, čeprav ga metoda lestvice ne uporablja.
    @Mock
    private KomentarRepository shrambaKomentarjev;

    private ReceptiNadzorna nadzorna;

    @BeforeEach
    void priprava() {
        // Ustvarimo pravo storitev in svež nadzorni razred; testna metoda storitve ne kliče.
        PrijavaStoritev prijavaStoritev = new PrijavaStoritev(shrambaUporabnikov);
        nadzorna = new ReceptiNadzorna(shrambaReceptov, prijavaStoritev, shrambaKomentarjev);
    }

    @Test
    @DisplayName("Lestvica vrne rezultate repozitorija in zahteva prvih 10 receptov")
    void pridobiTopVseckane_vracaRezultateInZahtevaDesetReceptov() {
        // Ponarejeni repozitorij bo vrnil dva recepta, kot da sta bila najdena v bazi.
        List<Recepti> pricakovani = List.of(new Recepti(), new Recepti());
        when(shrambaReceptov.najdiNajboljVseckane(any(Pageable.class))).thenReturn(pricakovani);

        // Pokličemo metodo, ki pripravi zahtevo za Top 10 lestvico.
        List<Recepti> rezultat = nadzorna.pridobiTopVseckane();

        // Nadzorna metoda mora vrniti seznam, ki ga je dobila od repozitorija.
        assertSame(pricakovani, rezultat);
        // Zahtevana je prva stran z največ desetimi recepti.
        verify(shrambaReceptov).najdiNajboljVseckane(eq(of(0, 10)));
    }

    @Test
    @DisplayName("Kadar ni receptov z všečki, metoda vrne prazen seznam")
    void pridobiTopVseckane_brezRezultatov_vrnePrazenSeznam() {
        // Simuliramo primer, ko repozitorij ne najde nobenega všečkanega recepta.
        when(shrambaReceptov.najdiNajboljVseckane(any(Pageable.class))).thenReturn(List.of());

        // Tudi v primeru brez rezultatov mora klic vrniti veljaven, prazen seznam.
        List<Recepti> rezultat = nadzorna.pridobiTopVseckane();

        assertEquals(List.of(), rezultat);
        verify(shrambaReceptov).najdiNajboljVseckane(any(Pageable.class));
        // Za pripravo lestvice se uporabniški in komentarni repozitorij ne uporabljata.
        verifyNoInteractions(shrambaUporabnikov, shrambaKomentarjev);
    }
}
