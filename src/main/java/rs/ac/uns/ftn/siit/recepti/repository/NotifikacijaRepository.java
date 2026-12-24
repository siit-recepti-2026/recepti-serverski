package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.NotifikacijaOdgovor;
import rs.ac.uns.ftn.siit.recepti.model.Notifikacija;

import java.util.List;

public interface NotifikacijaRepository extends JpaRepository<Notifikacija, Long> {
    List<NotifikacijaOdgovor> findAllByPrimalac_IdOrderByVremeKreiranjaDescIdDesc(Long primalacId);

    @Modifying
    @Transactional
    @Query("""
            update Notifikacija n set n.procitana = :procitana
            where n.id = :id and n.primalac.id = :primalacId
            """)
    int promeniStatus(long id, long primalacId, boolean procitana);
}
