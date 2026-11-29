package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.siit.recepti.model.Namirnica;

import java.util.List;

public interface NamirnicaRepository extends JpaRepository<Namirnica, Long> {

    //Aktivne namirnice po nazivu - deaktivirane (logicki obrisane) se ne nude za izbor
    List<Namirnica> findByAktivanTrueOrderByNazivAsc();
}