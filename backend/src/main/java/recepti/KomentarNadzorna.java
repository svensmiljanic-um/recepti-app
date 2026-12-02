package recepti;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@Tag(name = "Komentarji")
@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/recepti/{receptId}/komentarji")
public class KomentarNadzorna {
    private static final int MAX_BESEDILO = 500;

    private final KomentarRepository shrambaKomentarjev;
    private final ReceptiRepository shrambaReceptov;
    private final PrijavaStoritev prijavaStoritev;

    public KomentarNadzorna(KomentarRepository shrambaKomentarjev,
                            ReceptiRepository shrambaReceptov,
                            PrijavaStoritev prijavaStoritev) {
        this.shrambaKomentarjev = shrambaKomentarjev;
        this.shrambaReceptov = shrambaReceptov;
        this.prijavaStoritev = prijavaStoritev;
    }

    private ResponseEntity<Object> sporocilo(HttpStatus status, String besedilo) {
        return new ResponseEntity<>(Map.of("sporocilo", besedilo), status);
    }

    @Operation(summary = "Vrne komentarje recepta, od najnovejšega do najstarejšega")
    @GetMapping
    public ResponseEntity<Object> pridobiKomentarje(@PathVariable long receptId) {
        if (!shrambaReceptov.existsById(receptId)) {
            return sporocilo(HttpStatus.NOT_FOUND, "Recept ne obstaja.");
        }
        return new ResponseEntity<>(shrambaKomentarjev.findByReceptIdOrderByCasDescIdDesc(receptId), HttpStatus.OK);
    }

    @Operation(summary = "Doda komentar receptu (samo prijavljen uporabnik, sicer 401)")
    @PostMapping
    public ResponseEntity<Object> dodajKomentar(
            @PathVariable long receptId,
            @RequestHeader(value = "Authorization", required = false) String glava,
            @RequestBody KomentarZahteva zahteva) {
        Uporabnik uporabnik = prijavaStoritev.najdiPrijavljenega(glava);
        if (uporabnik == null) {
            return sporocilo(HttpStatus.UNAUTHORIZED, "Za komentiranje se prijavi.");
        }
        if (!shrambaReceptov.existsById(receptId)) {
            return sporocilo(HttpStatus.NOT_FOUND, "Recept ne obstaja.");
        }

        String besedilo = zahteva.besedilo() == null ? "" : zahteva.besedilo().trim();
        if (besedilo.isEmpty()) {
            return sporocilo(HttpStatus.BAD_REQUEST, "Komentar ne sme biti prazen.");
        }
        if (besedilo.length() > MAX_BESEDILO) {
            return sporocilo(HttpStatus.BAD_REQUEST, "Komentar je predolg (največ 500 znakov).");
        }

        Komentar komentar = new Komentar();
        komentar.setReceptId(receptId);
        komentar.setAvtor(uporabnik.getUporabniskoIme());
        komentar.setBesedilo(besedilo);
        komentar.setCas(LocalDateTime.now().withNano(0));
        return new ResponseEntity<>(shrambaKomentarjev.save(komentar), HttpStatus.OK);
    }

    @Operation(summary = "Izbriše komentar (samo administrator, sicer 401 ali 403)")
    @DeleteMapping("/{komentarId}")
    public ResponseEntity<Object> izbrisiKomentar(
            @PathVariable long receptId,
            @PathVariable long komentarId,
            @RequestHeader(value = "Authorization", required = false) String glava) {
        Uporabnik uporabnik = prijavaStoritev.najdiPrijavljenega(glava);
        if (uporabnik == null) {
            return sporocilo(HttpStatus.UNAUTHORIZED, "Nisi prijavljen.");
        }
        if (!"ADMINISTRATOR".equals(uporabnik.getVloga())) {
            return sporocilo(HttpStatus.FORBIDDEN, "Nimaš pravic za brisanje komentarjev.");
        }

        Komentar komentar = shrambaKomentarjev.findById(komentarId).orElse(null);
        if (komentar == null || komentar.getReceptId() != receptId) {
            return sporocilo(HttpStatus.NOT_FOUND, "Komentar ne obstaja.");
        }

        shrambaKomentarjev.delete(komentar);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
