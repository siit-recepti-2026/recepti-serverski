package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import rs.ac.uns.ftn.siit.recepti.model.Prijava;
import rs.ac.uns.ftn.siit.recepti.model.enums.StatusPrijave;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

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

    //Sve prijave za administratora, od najnovije, sa podnosiocem i prijavljenim sadrzajem u istom upitu (S2-13)
    @Query("""
            select p from Prijava p
            join fetch p.podnosilac
            left join fetch p.prijavljenRecept
            left join fetch p.prijavljenKomentar
            left join fetch p.prijavljenaFotografija
            order by p.datumPodnosenja desc, p.id desc
            """)
    List<Prijava> sveZaAdministratora();

    //Prijava o kojoj administrator odlucuje; zakljucava se red, da dva administratora ne odluce istovremeno (S2-14)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Prijava p where p.id = :id")
    Optional<Prijava> zaOdluku(@Param("id") Long id);
}