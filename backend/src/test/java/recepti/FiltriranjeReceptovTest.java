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

// Enotski testi za US-02: preverjajo izbiro poizvedbe pri filtriranju receptov.
@ExtendWith(MockitoExtension.class)
class FiltriranjeReceptovTest {

    // Ponaredek repozitorija prepreči dostop do prave podatkovne baze.
    @Mock
    private ReceptiRepository shrambaReceptov;

    // Potrebujemo ga samo za sestavo PrijavaStoritev, ki jo zahteva konstruktor nadzornega razreda.
    @Mock
    private UporabnikRepository shrambaUporabnikov;

    // Tudi komentarni repozitorij je potreben konstruktorju, vendar ga ti testi ne uporabljajo.
    @Mock
    private KomentarRepository shrambaKomentarjev;

    private ReceptiNadzorna nadzorna;

    @BeforeEach
    void priprava() {
        // Pred vsakim testom ustvarimo svež nadzorni razred z nadomestnimi repozitoriji.
        PrijavaStoritev prijavaStoritev = new PrijavaStoritev(shrambaUporabnikov);
        nadzorna = new ReceptiNadzorna(shrambaReceptov, prijavaStoritev, shrambaKomentarjev);
    }

    @Test
    @DisplayName("Izbrana kategorija in iskalni niz uporabita kategorično poizvedbo")
    void pridobiStran_izbranaKategorija_kliceKategoricnoPoizvedbo() {
        // Pripravimo recept in povemo ponarejenemu repozitoriju, kaj naj vrne za izbrano kategorijo.
        Recepti recept = new Recepti();
        recept.setIme("Jabolčna pita");
        Page<Recepti> pricakovanaStran = new PageImpl<>(List.of(recept));
        when(shrambaReceptov.najdiPoKategorijiInIskanju(eq("Sladica"), eq("jabolko"), any(Pageable.class)))
                .thenReturn(pricakovanaStran);

        // Izvedemo iskanje po nizu "jabolko" v kategoriji "Sladica" in na drugi strani rezultatov.
        Page<Recepti> rezultat = nadzorna.pridobiStran("jabolko", "Sladica", 1, 5);

        // Metoda mora vrniti stran, ki jo je pripravil ponarejeni repozitorij.
        assertSame(pricakovanaStran, rezultat);
        // Ujamemo Pageable, da preverimo številko strani, velikost in vrstni red.
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(shrambaReceptov).najdiPoKategorijiInIskanju(eq("Sladica"), eq("jabolko"), pageable.capture());
        assertEquals(1, pageable.getValue().getPageNumber());
        assertEquals(5, pageable.getValue().getPageSize());
        assertEquals(Sort.by("id").descending(), pageable.getValue().getSort());
        // Ker je kategorija podana, splošno iskanje ne sme biti uporabljeno.
        verify(shrambaReceptov, org.mockito.Mockito.never())
                .findByImeContainingIgnoreCaseOrSestavineContainingIgnoreCase(any(), any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Brez kategorije se uporabi splošno iskanje po imenu ali sestavinah")
    void pridobiStran_brezKategorije_kliceSplosnoIskanje() {
        // Ponaredek za splošno iskanje naj vrne eno stran z receptom.
        Page<Recepti> pricakovanaStran = new PageImpl<>(List.of(new Recepti()));
        when(shrambaReceptov.findByImeContainingIgnoreCaseOrSestavineContainingIgnoreCase(
                eq("testenine"), eq("testenine"), any(Pageable.class)))
                .thenReturn(pricakovanaStran);

        // Prazen niz kategorije pomeni, da filtriramo samo po iskalnem nizu.
        Page<Recepti> rezultat = nadzorna.pridobiStran("testenine", "", 0, 3);

        // Rezultat mora biti stran, ki jo je vrnil ponarejeni repozitorij.
        assertSame(pricakovanaStran, rezultat);
        // Iskalni niz se uporabi tako za ime kot za sestavine, stran pa se začne pri 0.
        verify(shrambaReceptov).findByImeContainingIgnoreCaseOrSestavineContainingIgnoreCase(
                eq("testenine"), eq("testenine"), eq(PageRequest.of(0, 3, Sort.by("id").descending())));
        // Brez kategorije se kategorična poizvedba ne sme klicati.
        verify(shrambaReceptov, org.mockito.Mockito.never())
                .najdiPoKategorijiInIskanju(any(), any(), any(Pageable.class));
    }
}
