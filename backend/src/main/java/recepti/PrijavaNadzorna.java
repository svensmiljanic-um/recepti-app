package recepti;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Prijava")
@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/auth")
public class PrijavaNadzorna {
    private static final int MIN_IME = 3; // najmanj znakov v uporabniškem imenu
    private static final int MAX_IME = 30; // največ znakov v uporabniškem imenu
    private static final int MIN_GESLO = 6; // najmanj znakov v geslu
    private static final int MAX_GESLO = 72; // BCrypt upošteva največ 72 znakov

    private final UporabnikRepository shrambaUporabnikov;
    private final PrijavaStoritev prijavaStoritev;
    private final BCryptPasswordEncoder kodirnik = new BCryptPasswordEncoder(); // zgoščuje in preverja gesla

    public PrijavaNadzorna(UporabnikRepository shrambaUporabnikov, PrijavaStoritev prijavaStoritev) {
        this.shrambaUporabnikov = shrambaUporabnikov;
        this.prijavaStoritev = prijavaStoritev;
    }

    // pripravi odgovor z enim sporočilom (obličje ga prikaže uporabniku)
    private ResponseEntity<Object> sporocilo(HttpStatus status, String besedilo) {
        return new ResponseEntity<>(Map.of("sporocilo", besedilo), status);
    }

    @Operation(summary = "Registrira novega uporabnika")
    @PostMapping("/registracija")
    public ResponseEntity<Object> registracija(@RequestBody PrijavaZahteva zahteva) {
        // uporabniška imena shranjujemo z malimi črkami, da se »Ana« in »ana« ne razlikujeta
        String ime = zahteva.uporabniskoIme() == null ? "" : zahteva.uporabniskoIme().trim().toLowerCase();
        String geslo = zahteva.geslo() == null ? "" : zahteva.geslo();

        // preverimo vnos
        if (ime.length() < MIN_IME || ime.length() > MAX_IME || !ime.matches("[A-Za-z0-9._]+")) {
            return sporocilo(HttpStatus.BAD_REQUEST,
                    "Uporabniško ime mora imeti 3 do 30 znakov (črke brez šumnikov, številke, pika ali podčrtaj).");
        }
        if (geslo.length() < MIN_GESLO) {
            return sporocilo(HttpStatus.BAD_REQUEST, "Geslo mora imeti vsaj 6 znakov.");
        }
        if (geslo.length() > MAX_GESLO) {
            return sporocilo(HttpStatus.BAD_REQUEST, "Geslo ne sme imeti več kot 72 znakov.");
        }

        // uporabniško ime mora biti prosto
        if (shrambaUporabnikov.existsByUporabniskoIme(ime)) {
            return sporocilo(HttpStatus.CONFLICT, "To uporabniško ime je že zasedeno.");
        }

        Uporabnik uporabnik = new Uporabnik();
        uporabnik.setUporabniskoIme(ime);
        uporabnik.setGeslo(kodirnik.encode(geslo)); // shranimo samo zgoščeno geslo
        uporabnik.setVloga("UPORABNIK"); // nihče se ne more sam registrirati kot administrator
        shrambaUporabnikov.save(uporabnik);

        return sporocilo(HttpStatus.OK, "Registracija je uspešna.");
    }

    @Operation(summary = "Prijavi uporabnika in vrne žeton")
    @PostMapping("/prijava")
    public ResponseEntity<Object> prijava(@RequestBody PrijavaZahteva zahteva) {
        // uporabniška imena shranjujemo z malimi črkami, da se »Ana« in »ana« ne razlikujeta
        String ime = zahteva.uporabniskoIme() == null ? "" : zahteva.uporabniskoIme().trim().toLowerCase();
        String geslo = zahteva.geslo() == null ? "" : zahteva.geslo();

        Uporabnik uporabnik = shrambaUporabnikov.findByUporabniskoIme(ime);

        // enako sporočilo za napačno ime in napačno geslo, da se ne izve, kateri uporabniki obstajajo
        if (uporabnik == null || !kodirnik.matches(geslo, uporabnik.getGeslo())) {
            return sporocilo(HttpStatus.UNAUTHORIZED, "Napačno uporabniško ime ali geslo.");
        }

        String zeton = prijavaStoritev.ustvariSejo(uporabnik.getUporabniskoIme());
        return new ResponseEntity<>(
                new PrijavaOdgovor(zeton, uporabnik.getUporabniskoIme(), uporabnik.getVloga()), HttpStatus.OK);
    }

    @Operation(summary = "Odjavi uporabnika")
    @PostMapping("/odjava")
    public ResponseEntity<Void> odjava(@RequestHeader(value = "Authorization", required = false) String glava) {
        prijavaStoritev.koncajSejo(glava);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // vrne podatke prijavljenega uporabnika (obličje to uporabi ob osvežitvi strani)
    @Operation(summary = "Vrne trenutno prijavljenega uporabnika")
    @GetMapping("/jaz")
    public ResponseEntity<Object> jaz(@RequestHeader(value = "Authorization", required = false) String glava) {
        Uporabnik uporabnik = prijavaStoritev.najdiPrijavljenega(glava);

        if (uporabnik == null) {
            return sporocilo(HttpStatus.UNAUTHORIZED, "Nisi prijavljen.");
        }

        return new ResponseEntity<>(
                Map.of("uporabniskoIme", uporabnik.getUporabniskoIme(), "vloga", uporabnik.getVloga()), HttpStatus.OK);
    }
}