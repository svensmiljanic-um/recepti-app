package recepti;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class Komentar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private long receptId;

    @Column(length = 30)
    private String avtor;

    @Column(length = 500)
    private String besedilo;

    private LocalDateTime cas;

    public Komentar() {
    }

    public long getId() {
        return id;
    }

    public long getReceptId() {
        return receptId;
    }

    public String getAvtor() {
        return avtor;
    }

    public String getBesedilo() {
        return besedilo;
    }

    public LocalDateTime getCas() {
        return cas;
    }

    public void setReceptId(long receptId) {
        this.receptId = receptId;
    }

    public void setAvtor(String avtor) {
        this.avtor = avtor;
    }

    public void setBesedilo(String besedilo) {
        this.besedilo = besedilo;
    }

    public void setCas(LocalDateTime cas) {
        this.cas = cas;
    }
}
