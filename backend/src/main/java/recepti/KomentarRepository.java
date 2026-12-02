package recepti;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface KomentarRepository extends JpaRepository<Komentar, Long> {

    List<Komentar> findByReceptIdOrderByCasDescIdDesc(long receptId);

    @Transactional
    void deleteByReceptId(long receptId);
}
