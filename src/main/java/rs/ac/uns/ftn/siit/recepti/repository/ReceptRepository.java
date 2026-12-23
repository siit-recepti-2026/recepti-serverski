package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.siit.recepti.model.Korisnik;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

//JpaSpecificationExecutor omogucava pretragu sa uslovima koji se kombinuju (S2-01, ReceptSpecifikacije)
public interface ReceptRepository extends JpaRepository<Recept, Long>, JpaSpecificationExecutor<Recept> {

    //Najnoviji recepti, bez uklonjenih (logicki obrisanih); koliko ih vraca odredjuje Pageable
    List<Recept> findByUklonjenFalseOrderByDatumObjaveDesc(Pageable pageable);

    //Recepti jednog autora za njegov profil (S1-11)
    Page<Recept> findByAutorAndUklonjenFalse(Korisnik autor, Pageable pageable);

    @Query("""
            select r from Recept r
            join fetch r.autor
            join fetch r.tipJela
            join fetch r.glavnaFotografija
            join fetch r.regionAutora
            left join fetch r.poreklo p
            where r.uklonjen = false
              and (:poPoreklu = false or p.id is not null)
            order by r.datumObjave desc, r.id desc
            """)
    List<Recept> zaMapu(@Param("poPoreklu") boolean poPoreklu);

    //Recepti kojima su sve namirnice u evidenciji korisnika (kolicina se ne gleda), najnoviji prvi
    @Query("""
            select r from Recept r
            where r.uklonjen = false
              and not exists (
                  select s from StavkaRecepta s
                  where s.recept = r
                    and s.namirnica.id not in (
                        select e.namirnica.id from StavkaEvidencije e
                        where e.vlasnik.id = :korisnikId))
            order by r.datumObjave desc
            """)
    List<Recept> moguZaPripremu(@Param("korisnikId") Long korisnikId, Pageable pageable);

    //Recept cija je ovo glavna fotografija (fotografija ne zna da je necija glavna, veza je samo u receptu)
    Optional<Recept> findFirstByGlavnaFotografijaId(Long fotografijaId);
}
