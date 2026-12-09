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

// Enotski testi za US-05: lestvica najbolj všečkanih receptov.
@ExtendWith(MockitoExtension.class)
class LestvicaVseckanihReceptovTest {

    @Mock
    private ReceptiRepository shrambaReceptov;

    @Mock
    private UporabnikRepository shrambaUporabnikov;

    @Mock
    private KomentarRepository shrambaKomentarjev;

    private ReceptiNadzorna nadzorna;

    @BeforeEach
    void priprava() {
        PrijavaStoritev prijavaStoritev = new PrijavaStoritev(shrambaUporabnikov);
        nadzorna = new ReceptiNadzorna(shrambaReceptov, prijavaStoritev, shrambaKomentarjev);
    }

    @Test
    @DisplayName("Lestvica vrne rezultate repozitorija in zahteva prvih 10 receptov")
    void pridobiTopVseckane_vracaRezultateInZahtevaDesetReceptov() {
        List<Recepti> pricakovani = List.of(new Recepti(), new Recepti());
        when(shrambaReceptov.najdiNajboljVseckane(any(Pageable.class))).thenReturn(pricakovani);

        List<Recepti> rezultat = nadzorna.pridobiTopVseckane();

        assertSame(pricakovani, rezultat);
        verify(shrambaReceptov).najdiNajboljVseckane(eq(of(0, 10)));
    }

    @Test
    @DisplayName("Kadar ni receptov z všečki, metoda vrne prazen seznam")
    void pridobiTopVseckane_brezRezultatov_vrnePrazenSeznam() {
        when(shrambaReceptov.najdiNajboljVseckane(any(Pageable.class))).thenReturn(List.of());

        List<Recepti> rezultat = nadzorna.pridobiTopVseckane();

        assertEquals(List.of(), rezultat);
        verify(shrambaReceptov).najdiNajboljVseckane(any(Pageable.class));
        verifyNoInteractions(shrambaUporabnikov, shrambaKomentarjev);
    }
}
