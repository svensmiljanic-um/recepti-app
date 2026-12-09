package recepti;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Enotski testi za US-02: filtriranje receptov po kategoriji.
@ExtendWith(MockitoExtension.class)
class FiltriranjeReceptovTest {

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
    @DisplayName("Izbrana kategorija in iskalni niz uporabita kategorično poizvedbo")
    void pridobiStran_izbranaKategorija_kliceKategoricnoPoizvedbo() {
        Recepti recept = new Recepti();
        recept.setIme("Jabolčna pita");
        Page<Recepti> pricakovanaStran = new PageImpl<>(List.of(recept));
        when(shrambaReceptov.najdiPoKategorijiInIskanju(eq("Sladica"), eq("jabolko"), any(Pageable.class)))
                .thenReturn(pricakovanaStran);

        Page<Recepti> rezultat = nadzorna.pridobiStran("jabolko", "Sladica", 1, 5);

        assertSame(pricakovanaStran, rezultat);
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(shrambaReceptov).najdiPoKategorijiInIskanju(eq("Sladica"), eq("jabolko"), pageable.capture());
        assertEquals(1, pageable.getValue().getPageNumber());
        assertEquals(5, pageable.getValue().getPageSize());
        assertEquals(Sort.by("id").descending(), pageable.getValue().getSort());
        verify(shrambaReceptov, org.mockito.Mockito.never())
                .findByImeContainingIgnoreCaseOrSestavineContainingIgnoreCase(any(), any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Brez kategorije se uporabi splošno iskanje po imenu ali sestavinah")
    void pridobiStran_brezKategorije_kliceSplosnoIskanje() {
        Page<Recepti> pricakovanaStran = new PageImpl<>(List.of(new Recepti()));
        when(shrambaReceptov.findByImeContainingIgnoreCaseOrSestavineContainingIgnoreCase(
                eq("testenine"), eq("testenine"), any(Pageable.class)))
                .thenReturn(pricakovanaStran);

        Page<Recepti> rezultat = nadzorna.pridobiStran("testenine", "", 0, 3);

        assertSame(pricakovanaStran, rezultat);
        verify(shrambaReceptov).findByImeContainingIgnoreCaseOrSestavineContainingIgnoreCase(
                eq("testenine"), eq("testenine"), eq(PageRequest.of(0, 3, Sort.by("id").descending())));
        verify(shrambaReceptov, org.mockito.Mockito.never())
                .najdiPoKategorijiInIskanju(any(), any(), any(Pageable.class));
    }
}
