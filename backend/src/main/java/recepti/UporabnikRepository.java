package recepti;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UporabnikRepository extends JpaRepository<Uporabnik, Long> {

    // poišče uporabnika po uporabniškem imenu (vrne null, če ga ni)
    Uporabnik findByUporabniskoIme(String uporabniskoIme);

    // preveri, ali uporabniško ime že obstaja
    boolean existsByUporabniskoIme(String uporabniskoIme);
}