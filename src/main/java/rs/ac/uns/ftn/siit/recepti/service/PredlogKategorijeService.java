package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.DetaljiPredlogaKategorije;
import rs.ac.uns.ftn.siit.recepti.dto.PredlogKategorijeZahtev;
import rs.ac.uns.ftn.siit.recepti.exception.NeispravanZahtevException;
import rs.ac.uns.ftn.siit.recepti.exception.NeuspesnaPrijavaException;
import rs.ac.uns.ftn.siit.recepti.exception.NijePronadjenoException;
import rs.ac.uns.ftn.siit.recepti.model.Namirnica;
import rs.ac.uns.ftn.siit.recepti.model.Notifikacija;
import rs.ac.uns.ftn.siit.recepti.model.PredlogKategorije;
import rs.ac.uns.ftn.siit.recepti.model.enums.TipNotifikacije;
import rs.ac.uns.ftn.siit.recepti.model.enums.UlogaKorisnika;
import rs.ac.uns.ftn.siit.recepti.repository.KorisnikRepository;
import rs.ac.uns.ftn.siit.recepti.repository.NamirnicaRepository;
import rs.ac.uns.ftn.siit.recepti.repository.NotifikacijaRepository;
import rs.ac.uns.ftn.siit.recepti.repository.PredlogKategorijeRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PredlogKategorijeService {
    private final PredlogKategorijeRepository predlozi;
    private final NamirnicaRepository namirnice;
    private final KorisnikRepository korisnici;
    private final NotifikacijaRepository notifikacije;

    @Transactional(readOnly = true)
    public DetaljiPredlogaKategorije detalji(long korisnikId, long id) {
        return predlozi.findByIdAndPodnosilac_Id(id, korisnikId)
                .map(DetaljiPredlogaKategorije::od)
                .orElseThrow(() -> new NijePronadjenoException("Predlog nije pronađen."));
    }

    @Transactional
    public long podnesi(long korisnikId, PredlogKategorijeZahtev zahtev) {
        var podnosilac = korisnici.findById(korisnikId)
                .filter(k -> k.isAktiviran())
                .orElseThrow(() -> new NeuspesnaPrijavaException("Nalog više nije dostupan."));
        Namirnica namirnica = namirnice.findById(zahtev.namirnicaId())
                .filter(Namirnica::isAktivan)
                .orElseThrow(() -> new NeispravanZahtevException("Izabrana namirnica nije dostupna."));
        LocalDateTime sada = LocalDateTime.now();

        PredlogKategorije predlog = new PredlogKategorije();
        predlog.setElement(namirnica.getNaziv());
        predlog.setPredlozeniNaziv(zahtev.predlozeniNaziv());
        predlog.setObjasnjenje(zahtev.objasnjenje());
        predlog.setPodnosilac(podnosilac);
        predlog.setDatumPodnosenja(sada);
        long id = predlozi.save(predlog).getId();

        for (var administrator : korisnici.findAllByUlogaAndAktiviranTrue(UlogaKorisnika.ADMINISTRATOR)) {
            Notifikacija notifikacija = new Notifikacija();
            notifikacija.setNaslov("Novi predlog kategorije");
            notifikacija.setPoruka("Za namirnicu „%s“ predložena je kategorija „%s“."
                    .formatted(namirnica.getNaziv(), predlog.getPredlozeniNaziv()));
            notifikacija.setTip(TipNotifikacije.NOVI_PREDLOG);
            notifikacija.setVremeKreiranja(sada);
            notifikacija.setIdSadrzaja(id);
            notifikacija.setPrimalac(administrator);
            notifikacije.save(notifikacija);
        }
        return id;
    }
}
