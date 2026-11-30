package prijava;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// uporabniški račun (ena vrstica v tabeli uporabnik)
@Entity
public class Uporabnik {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(unique = true, length = 30)
    private String uporabniskoIme; // vsak račun ima drugačno uporabniško ime

    @Column(length = 100)
    private String geslo; // shranjena je samo zgoščena vrednost (BCrypt), nikoli pravo geslo

    @Column(length = 20)
    private String vloga; // UPORABNIK ali ADMINISTRATOR

    public Uporabnik() {
    }

    public long getId() {
        return id;
    }

    public String getUporabniskoIme() {
        return uporabniskoIme;
    }

    public String getGeslo() {
        return geslo;
    }

    public String getVloga() {
        return vloga;
    }

    public void setUporabniskoIme(String uporabniskoIme) {
        this.uporabniskoIme = uporabniskoIme;
    }

    public void setGeslo(String geslo) {
        this.geslo = geslo;
    }

    public void setVloga(String vloga) {
        this.vloga = vloga;
    }
}