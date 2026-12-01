package recepti;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

// ob zagonu ustvari administratorja, če je nastavljena okoljska spremenljivka ADMIN_GESLO
// geslo ni zapisano v kodi, zato ga nastaviš sam (podobno kot DB_PASSWORD)
@Component
public class ZacetniPodatki implements CommandLineRunner {

    private final UporabnikRepository shrambaUporabnikov;

    @Value("${ADMIN_GESLO:}")
    private String adminGeslo; // če spremenljivka ni nastavljena, je prazno

    public ZacetniPodatki(UporabnikRepository shrambaUporabnikov) {
        this.shrambaUporabnikov = shrambaUporabnikov;
    }

    @Override
    public void run(String... args) {
        // brez gesla administratorja ne ustvarimo, če pa že obstaja, ga pustimo pri miru
        if (adminGeslo.isEmpty() || shrambaUporabnikov.existsByUporabniskoIme("admin")) {
            return;
        }

        Uporabnik admin = new Uporabnik();
        admin.setUporabniskoIme("admin");
        admin.setGeslo(new BCryptPasswordEncoder().encode(adminGeslo));
        admin.setVloga("ADMINISTRATOR");
        shrambaUporabnikov.save(admin);
    }
}