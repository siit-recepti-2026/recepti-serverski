package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.siit.recepti.model.StavkaEvidencije;

import java.util.List;
import java.util.Optional;

public interface StavkaEvidencijeRepository extends JpaRepository<StavkaEvidencije, Long> {

    //Sve stavke jednog korisnika, poredjane po nazivu namirnice
    List<StavkaEvidencije> findByVlasnikIdOrderByNamirnicaNazivAsc(Long vlasnikId);

    //Stavka samo ako pripada tom korisniku; tudja stavka se ponasa kao da ne postoji
    Optional<StavkaEvidencije> findByIdAndVlasnikId(Long id, Long vlasnikId);
}