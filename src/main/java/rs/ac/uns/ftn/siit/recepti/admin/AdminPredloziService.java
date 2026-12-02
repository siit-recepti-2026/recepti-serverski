package rs.ac.uns.ftn.siit.recepti.admin;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.admin.AdminPredloziController.Odluka;
import rs.ac.uns.ftn.siit.recepti.admin.AdminPredloziController.OdlukaZahtev;
import rs.ac.uns.ftn.siit.recepti.exception.KonfliktException;
import rs.ac.uns.ftn.siit.recepti.exception.NeispravanZahtevException;
import rs.ac.uns.ftn.siit.recepti.exception.NijePronadjenoException;
import rs.ac.uns.ftn.siit.recepti.model.KategorijaNamirnice;
import rs.ac.uns.ftn.siit.recepti.model.Notifikacija;
import rs.ac.uns.ftn.siit.recepti.model.PredlogKategorije;
import rs.ac.uns.ftn.siit.recepti.model.enums.StatusPredloga;
import rs.ac.uns.ftn.siit.recepti.model.enums.TipNotifikacije;
import rs.ac.uns.ftn.siit.recepti.repository.NotifikacijaRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminPredloziService {
    private final EntityManager entityManager;
    private final NotifikacijaRepository notifikacije;

    @Transactional(readOnly = true)
    public List<AdminPredlogOdgovor> pregled() {
        return entityManager.createQuery("""
                        select p from PredlogKategorije p
                        join fetch p.podnosilac left join fetch p.usvojenaKategorija
                        order by p.datumPodnosenja desc, p.id desc
                        """, PredlogKategorije.class)
                .getResultList().stream().map(AdminPredlogOdgovor::od).toList();
    }

    @Transactional
    public AdminPredlogOdgovor odluci(long id, OdlukaZahtev zahtev) {
        var predlog = entityManager.find(PredlogKategorije.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (predlog == null) {
            throw new NijePronadjenoException("Predlog nije pronađen.");
        }
        if (predlog.getStatus() != StatusPredloga.NA_CEKANJU) {
            throw new KonfliktException("odluka", "Predlog je već obrađen.");
        }

        var kategorija = switch (zahtev.odluka()) {
            case PRIHVATI -> prihvacenaKategorija(predlog.getPredlozeniNaziv());
            case ODBIJ -> null;
            case PREDLOZI_DRUGU -> drugaKategorija(zahtev.kategorijaId(), predlog.getPredlozeniNaziv());
        };
        // Odbijen originalni naziv i sačuvana alternativa predstavljaju predlog druge kategorije.
        predlog.setStatus(zahtev.odluka() == Odluka.PRIHVATI ? StatusPredloga.PRIHVACEN : StatusPredloga.ODBIJEN);
        predlog.setUsvojenaKategorija(kategorija);
        predlog.setOdgovorAdministratora(zahtev.odgovor());
        obavestiPodnosioca(predlog, zahtev.odluka());
        return AdminPredlogOdgovor.od(predlog);
    }

    private KategorijaNamirnice prihvacenaKategorija(String naziv) {
        var kategorija = entityManager.createQuery(
                        "select k from KategorijaNamirnice k where k.naziv = :naziv", KategorijaNamirnice.class)
                .setParameter("naziv", naziv)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getSingleResultOrNull();
        if (kategorija == null) {
            kategorija = new KategorijaNamirnice();
            kategorija.setNaziv(naziv);
            try {
                entityManager.persist(kategorija);
            } catch (ConstraintViolationException e) {
                if ("23505".equals(e.getSQLState())) {
                    throw new KonfliktException("kategorija", "Kategorija je upravo dodata. Pokušaj ponovo.");
                }
                throw e;
            }
        }
        kategorija.setAktivan(true);
        return kategorija;
    }

    private KategorijaNamirnice drugaKategorija(Long id, String predlozeniNaziv) {
        if (id == null) {
            throw new NeispravanZahtevException("Izaberi drugu kategoriju.");
        }
        var kategorija = entityManager.find(KategorijaNamirnice.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (kategorija == null || !kategorija.isAktivan()
                || kategorija.getNaziv().equalsIgnoreCase(predlozeniNaziv)) {
            throw new NeispravanZahtevException("Izaberi drugu aktivnu kategoriju.");
        }
        return kategorija;
    }

    private void obavestiPodnosioca(PredlogKategorije predlog, Odluka odluka) {
        String opis = "Predlog kategorije „%s“ za namirnicu „%s“".formatted(
                predlog.getPredlozeniNaziv(), predlog.getElement());
        String poruka = switch (odluka) {
            case PRIHVATI -> opis + " je prihvaćen.";
            case ODBIJ -> opis + " je odbijen.";
            case PREDLOZI_DRUGU -> opis + " nije prihvaćen. Predložena je kategorija „"
                    + predlog.getUsvojenaKategorija().getNaziv() + "“.";
        };
        if (predlog.getOdgovorAdministratora() != null) {
            poruka += "\n" + predlog.getOdgovorAdministratora();
        }

        var notifikacija = new Notifikacija();
        notifikacija.setNaslov("Odluka o predlogu kategorije");
        notifikacija.setPoruka(poruka);
        notifikacija.setTip(TipNotifikacije.ODLUKA_O_PREDLOGU);
        notifikacija.setVremeKreiranja(LocalDateTime.now());
        notifikacija.setIdSadrzaja(predlog.getId());
        notifikacija.setPrimalac(predlog.getPodnosilac());
        notifikacije.save(notifikacija);
    }
}
