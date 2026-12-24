package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.siit.recepti.model.TipIshrane;

import java.util.List;

public interface TipIshraneRepository extends JpaRepository<TipIshrane, Long> {

    //Aktivni tipovi po nazivu - deaktivirane administrator vise ne nudi za nove recepte
    List<TipIshrane> findByAktivanTrueOrderByNazivAsc();
}
