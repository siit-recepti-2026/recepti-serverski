package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.siit.recepti.model.PredlogKategorije;

import java.util.Optional;

public interface PredlogKategorijeRepository extends JpaRepository<PredlogKategorije, Long> {
    Optional<PredlogKategorije> findByIdAndPodnosilac_Id(long id, long korisnikId);
}
