package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.siit.recepti.model.Prijava;
import rs.ac.uns.ftn.siit.recepti.model.enums.StatusPrijave;

import java.util.List;
import java.util.Optional;

//Prijave neprikladnog sadrzaja (ne prijava na sistem, to je PrijavaService)
public interface PrijavaRepository extends JpaRepository<Prijava, Long> {

    //Da li korisnik vec ima prijavu ovog recepta sa datim statusom
    boolean existsByPodnosilacIdAndPrijavljenReceptIdAndStatus(
            Long podnosilacId, Long receptId, StatusPrijave status);

    //Da li korisnik vec ima prijavu ove fotografije sa datim statusom
    boolean existsByPodnosilacIdAndPrijavljenaFotografijaIdAndStatus(
            Long podnosilacId, Long fotografijaId, StatusPrijave status);

    //Sve prijave korisnika, od najnovije
    List<Prijava> findByPodnosilacIdOrderByDatumPodnosenjaDesc(Long podnosilacId);

    //Prijava samo ako je podneo ovaj korisnik
    Optional<Prijava> findByIdAndPodnosilacId(Long id, Long podnosilacId);

    //Da li korisnik vec ima prijavu ovog komentara sa datim statusom
    boolean existsByPodnosilacIdAndPrijavljenKomentarIdAndStatus(
            Long podnosilacId, Long komentarId, StatusPrijave status);
}