package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.siit.recepti.model.Alergen;

import java.util.List;

public interface AlergenRepository extends JpaRepository<Alergen, Long> {

    //Aktivni alergeni po nazivu - predefinisana lista za izbor u filteru pretrage (S2-03)
    List<Alergen> findByAktivanTrueOrderByNazivAsc();
}