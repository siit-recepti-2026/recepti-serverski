package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.siit.recepti.model.Komentar;

import java.util.List;
import java.util.Optional;

public interface KomentarRepository extends JpaRepository<Komentar, Long> {

    //Svi vidljivi komentari i odgovori recepta zajedno sa autorom, od najstarijeg; stablo se slaze u servisu
    @Query("select k from Komentar k join fetch k.autor a left join fetch a.profilnaSlika "
            + "left join fetch k.fotografije "
            + "where k.recept.id = :receptId and k.uklonjen = false order by k.datumObjave asc")
    List<Komentar> vidljiviZaRecept(@Param("receptId") Long receptId);

    //Komentar koji nije uklonjen, npr. kao roditelj odgovora
    Optional<Komentar> findByIdAndUklonjenFalse(Long id);

    //Komentar samo ako je ovaj korisnik autor i ako nije uklonjen (izmena i brisanje)
    Optional<Komentar> findByIdAndAutorIdAndUklonjenFalse(Long id, Long autorId);
}