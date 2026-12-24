package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.siit.recepti.model.TipObroka;

import java.util.List;

public interface TipObrokaRepository extends JpaRepository<TipObroka, Long> {

    //Aktivni tipovi po nazivu - deaktivirane administrator vise ne nudi za nove recepte
    List<TipObroka> findByAktivanTrueOrderByNazivAsc();
}
