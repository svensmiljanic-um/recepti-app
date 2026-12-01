package recepti;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// hrani prijavljene uporabnike: vsaka prijava dobi žeton, ki ga obličje pošilja z vsako zahtevo
// seje so v pomnilniku, zato se ob ponovnem zagonu zaledja vsi odjavijo
@Service
public class PrijavaStoritev {
    private static final String ZACETEK_GLAVE = "Bearer ";

    // žeton -> uporabniško ime prijavljenega uporabnika
    private final Map<String, String> seje = new ConcurrentHashMap<>();

    private final UporabnikRepository shrambaUporabnikov;

    public PrijavaStoritev(UporabnikRepository shrambaUporabnikov) {
        this.shrambaUporabnikov = shrambaUporabnikov;
    }

    // ustvari novo sejo in vrne žeton
    public String ustvariSejo(String uporabniskoIme) {
        String zeton = UUID.randomUUID().toString();
        seje.put(zeton, uporabniskoIme);
        return zeton;
    }

    // konča sejo (odjava); glava je oblike "Bearer <zeton>"
    public void koncajSejo(String glava) {
        String zeton = preberiZeton(glava);
        if (zeton != null) {
            seje.remove(zeton);
        }
    }

    // vrne prijavljenega uporabnika ali null, če žeton manjka ali ni veljaven
    // to metodo lahko uporabijo tudi drugi kontrolerji, ko preverjajo prijavo ali vlogo
    public Uporabnik najdiPrijavljenega(String glava) {
        String zeton = preberiZeton(glava);
        if (zeton == null) {
            return null;
        }
        String uporabniskoIme = seje.get(zeton);
        if (uporabniskoIme == null) {
            return null;
        }
        return shrambaUporabnikov.findByUporabniskoIme(uporabniskoIme);
    }

    // iz glave "Bearer <zeton>" vzame samo žeton
    private String preberiZeton(String glava) {
        if (glava == null || !glava.startsWith(ZACETEK_GLAVE)) {
            return null;
        }
        return glava.substring(ZACETEK_GLAVE.length()).trim();
    }
}