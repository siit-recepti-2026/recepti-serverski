package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.siit.recepti.model.TipJela;

import java.util.List;

public interface TipJelaRepository extends JpaRepository<TipJela, Long> {

    //Aktivni tipovi po nazivu - deaktivirane administrator vise ne nudi za nove recepte
    List<TipJela> findByAktivanTrueOrderByNazivAsc();
}
