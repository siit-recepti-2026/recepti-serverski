package rs.ac.uns.ftn.siit.recepti.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.MestoSadrzaja;
import rs.ac.uns.ftn.siit.recepti.exception.KonfliktException;
import rs.ac.uns.ftn.siit.recepti.exception.NeispravnoPoljeException;
import rs.ac.uns.ftn.siit.recepti.exception.NijePronadjenoException;
import rs.ac.uns.ftn.siit.recepti.model.Notifikacija;
import rs.ac.uns.ftn.siit.recepti.model.Prijava;
import rs.ac.uns.ftn.siit.recepti.model.enums.StatusPrijave;
import rs.ac.uns.ftn.siit.recepti.model.enums.TipNotifikacije;
import rs.ac.uns.ftn.siit.recepti.repository.PrijavaRepository;
import rs.ac.uns.ftn.siit.recepti.service.KomentarService;
import rs.ac.uns.ftn.siit.recepti.service.MestoSadrzajaService;
import rs.ac.uns.ftn.siit.recepti.service.NotifikacijaService;
import rs.ac.uns.ftn.siit.recepti.service.ReceptService;

import java.time.LocalDateTime;
import java.util.List;

//Pregled prijava neprikladnog sadrzaja (S2-13) i odluka o prijavi (S2-14) za administratora
@Service
@RequiredArgsConstructor
public class AdminPrijaveService {
    private final PrijavaRepository prijavaRepository;
    private final MestoSadrzajaService mestoSadrzajaService;
    private final ReceptService receptService;
    private final KomentarService komentarService;
    private final NotifikacijaService notifikacijaService;

    //Sve prijave, od najnovije; podela na aktivne i obradjene, sortiranje i pretraga su na klijentu
    @Transactional(readOnly = true)
    public List<AdminPrijavaOdgovor> pregled() {
        return prijavaRepository.sveZaAdministratora().stream()
                .map(prijava -> AdminPrijavaOdgovor.od(prijava, mestoSadrzajaService.odredi(prijava)))
                .toList();
    }

    //Odlucuje se samo o novoj prijavi; podnosilac posle odluke dobija notifikaciju (S2-14)
    @Transactional
    public AdminPrijavaOdgovor odluci(Long id, OdlukaOPrijaviZahtev zahtev) {
        Prijava prijava = prijavaRepository.zaOdluku(id)
                .orElseThrow(() -> new NijePronadjenoException("Prijava ne postoji"));
        if (prijava.getStatus() != StatusPrijave.NOVA) {
            throw new KonfliktException("odluka", "O ovoj prijavi je vec odluceno ili je povucena");
        }

        if (zahtev.prihvacena()) {
            prijava.setStatus(StatusPrijave.PRIHVACENA);
            if (zahtev.ukloniSadrzaj()) {
                ukloniSadrzaj(prijava);
            }
        } else {
            if (zahtev.razlogOdbijanja() == null) {
                throw new NeispravnoPoljeException("razlogOdbijanja", "Razlog odbijanja je obavezan");
            }
            prijava.setStatus(StatusPrijave.ODBIJENA);
            prijava.setRazlogOdbijanja(zahtev.razlogOdbijanja());
        }
        prijava.setDatumObrade(LocalDateTime.now());

        MestoSadrzaja mesto = mestoSadrzajaService.odredi(prijava);
        obavestiPodnosioca(prijava, mesto, zahtev.prihvacena() && zahtev.ukloniSadrzaj());
        return AdminPrijavaOdgovor.od(prijava, mesto);
    }

    //Uklanjanje je logicko: recept i komentar (sa odgovorima) se oznacavaju kao uklonjeni, fotografija takodje
    private void ukloniSadrzaj(Prijava prijava) {
        if (prijava.getPrijavljenRecept() != null) {
            receptService.ukloni(prijava.getPrijavljenRecept());
        } else if (prijava.getPrijavljenKomentar() != null) {
            komentarService.ukloniSaOdgovorima(prijava.getPrijavljenKomentar());
        } else {
            prijava.getPrijavljenaFotografija().setUklonjena(true);
        }
    }

    private void obavestiPodnosioca(Prijava prijava, MestoSadrzaja mesto, boolean uklonjeno) {
        String opis = "Vaša prijava " + opisSadrzaja(prijava, mesto);
        String poruka = prijava.getStatus() == StatusPrijave.PRIHVACENA
                ? opis + " je prihvaćena." + (uklonjeno ? " Prijavljeni sadržaj je uklonjen." : "")
                : opis + " je odbijena.\nRazlog: " + prijava.getRazlogOdbijanja();

        Notifikacija notifikacija = new Notifikacija();
        notifikacija.setNaslov("Odluka o prijavi");
        notifikacija.setPoruka(poruka);
        notifikacija.setTip(TipNotifikacije.ODLUKA_O_PRIJAVI);
        notifikacija.setVremeKreiranja(LocalDateTime.now());
        notifikacija.setIdSadrzaja(prijava.getId());
        notifikacija.setPrimalac(prijava.getPodnosilac());
        notifikacijaService.sacuvaj(notifikacija);
    }

    //Npr. "recepta „Proja“" ili "komentara na receptu „Pica margarita“"
    private String opisSadrzaja(Prijava prijava, MestoSadrzaja mesto) {
        String sadrzaj = prijava.getPrijavljenRecept() != null ? "recepta"
                : prijava.getPrijavljenKomentar() != null ? "komentara" : "fotografije";
        if (mesto.nazivRecepta() == null) {
            return sadrzaj;
        }
        return prijava.getPrijavljenRecept() != null
                ? sadrzaj + " „" + mesto.nazivRecepta() + "“"
                : sadrzaj + " na receptu „" + mesto.nazivRecepta() + "“";
    }
}