package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.MestoSadrzaja;
import rs.ac.uns.ftn.siit.recepti.dto.PrijavaSadrzajaOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.PrijavaSadrzajaZahtev;
import rs.ac.uns.ftn.siit.recepti.exception.KonfliktException;
import rs.ac.uns.ftn.siit.recepti.exception.NijePronadjenoException;
import rs.ac.uns.ftn.siit.recepti.model.Fotografija;
import rs.ac.uns.ftn.siit.recepti.model.Komentar;
import rs.ac.uns.ftn.siit.recepti.model.Korisnik;
import rs.ac.uns.ftn.siit.recepti.model.Notifikacija;
import rs.ac.uns.ftn.siit.recepti.model.Prijava;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.model.enums.StatusPrijave;
import rs.ac.uns.ftn.siit.recepti.model.enums.TipNotifikacije;
import rs.ac.uns.ftn.siit.recepti.model.enums.UlogaKorisnika;
import rs.ac.uns.ftn.siit.recepti.repository.*;

import java.time.LocalDateTime;
import java.util.List;

//Prijave neprikladnog sadrzaja (recept, komentar ili fotografija); prijava na sistem je u PrijavaService
@Service
@RequiredArgsConstructor
public class PrijavaSadrzajaService {

    private final PrijavaRepository prijavaRepository;
    private final ReceptRepository receptRepository;
    private final FotografijaRepository fotografijaRepository;
    private final KorisnikRepository korisnikRepository;
    private final KomentarRepository komentarRepository;
    private final MestoSadrzajaService mestoSadrzajaService;
    private final NotifikacijaService notifikacijaService;

    //Cuva prijavu i u istoj transakciji obavestava administratore
    @Transactional
    public PrijavaSadrzajaOdgovor prijavi(Long korisnikId, PrijavaSadrzajaZahtev zahtev) {
        Prijava prijava = new Prijava();
        if (zahtev.receptId() != null) {
            prijava.setPrijavljenRecept(receptZaPrijavu(korisnikId, zahtev.receptId()));
        } else if (zahtev.fotografijaId() != null) {
            prijava.setPrijavljenaFotografija(fotografijaZaPrijavu(korisnikId, zahtev.fotografijaId()));
        } else {
            prijava.setPrijavljenKomentar(komentarZaPrijavu(korisnikId, zahtev.komentarId()));
        }
        prijava.setPodnosilac(korisnikRepository.getReferenceById(korisnikId));
        prijava.setRazlog(zahtev.razlog().trim());
        prijava.setDatumPodnosenja(LocalDateTime.now());
        prijava.setStatus(StatusPrijave.NOVA);
        prijavaRepository.save(prijava);

        MestoSadrzaja mesto = mestoSadrzajaService.odredi(prijava);
        obavestiAdministratore(prijava, mesto);
        return PrijavaSadrzajaOdgovor.od(prijava, mesto);
    }

    //Svaki aktivan administrator dobija notifikaciju; idSadrzaja je id prijave, pa se iz notifikacije otvara bas ta prijava
    private void obavestiAdministratore(Prijava prijava, MestoSadrzaja mesto) {
        String poruka = "Korisnik %s je poslao prijavu %s."
                .formatted(prijava.getPodnosilac().getKorisnickoIme(), mestoSadrzajaService.opis(prijava, mesto));
        for (Korisnik administrator : korisnikRepository.findAllByUlogaAndAktiviranTrue(UlogaKorisnika.ADMINISTRATOR)) {
            Notifikacija notifikacija = new Notifikacija();
            notifikacija.setNaslov("Nova prijava sadržaja");
            notifikacija.setPoruka(poruka);
            notifikacija.setTip(TipNotifikacije.NOVA_PRIJAVA);
            notifikacija.setVremeKreiranja(prijava.getDatumPodnosenja());
            notifikacija.setIdSadrzaja(prijava.getId());
            notifikacija.setPrimalac(administrator);
            notifikacijaService.sacuvaj(notifikacija);
        }
    }

    //Recept mora da postoji i da nije uklonjen; korisnik ga ne prijavljuje ponovo dok mu je prijava nova
    private Recept receptZaPrijavu(Long korisnikId, Long receptId) {
        Recept recept = receptRepository.findById(receptId)
                .filter(r -> !r.isUklonjen())
                .orElseThrow(() -> new NijePronadjenoException("Recept nije pronadjen"));
        if (prijavaRepository.existsByPodnosilacIdAndPrijavljenReceptIdAndStatus(
                korisnikId, receptId, StatusPrijave.NOVA)) {
            throw new KonfliktException("receptId", "Ovaj recept ste vec prijavili");
        }
        return recept;
    }

    //Isto pravilo za fotografiju
    private Fotografija fotografijaZaPrijavu(Long korisnikId, Long fotografijaId) {
        Fotografija fotografija = fotografijaRepository.findById(fotografijaId)
                .filter(f -> !f.isUklonjena())
                .orElseThrow(() -> new NijePronadjenoException("Fotografija nije pronadjena"));
        if (prijavaRepository.existsByPodnosilacIdAndPrijavljenaFotografijaIdAndStatus(
                korisnikId, fotografijaId, StatusPrijave.NOVA)) {
            throw new KonfliktException("fotografijaId", "Ovu fotografiju ste vec prijavili");
        }
        return fotografija;
    }
    //Isto pravilo za komentar
    private Komentar komentarZaPrijavu(Long korisnikId, Long komentarId) {
        Komentar komentar = komentarRepository.findByIdAndUklonjenFalse(komentarId)
                .orElseThrow(() -> new NijePronadjenoException("Komentar nije pronadjen"));
        if (prijavaRepository.existsByPodnosilacIdAndPrijavljenKomentarIdAndStatus(
                korisnikId, komentarId, StatusPrijave.NOVA)) {
            throw new KonfliktException("komentarId", "Ovaj komentar ste vec prijavili");
        }
        return komentar;
    }

    //Prijave korisnika sa statusom, od najnovije (S2-12)
    @Transactional(readOnly = true)
    public List<PrijavaSadrzajaOdgovor> moje(Long korisnikId) {
        return prijavaRepository.findByPodnosilacIdOrderByDatumPodnosenjaDesc(korisnikId).stream()
                .map(this::odgovor)
                .toList();
    }

    //Prijava se povlaci samo dok je nova; posle odluke administratora vise ne moze
    @Transactional
    public PrijavaSadrzajaOdgovor povuci(Long korisnikId, Long id) {
        Prijava prijava = prijavaRepository.findByIdAndPodnosilacId(id, korisnikId)
                .orElseThrow(() -> new NijePronadjenoException("Prijava nije pronadjena"));
        if (prijava.getStatus() != StatusPrijave.NOVA) {
            throw new KonfliktException("status", "Prijava se moze povuci samo dok je nova");
        }
        prijava.setStatus(StatusPrijave.POVUCENA);
        return odgovor(prijava);
    }

    private PrijavaSadrzajaOdgovor odgovor(Prijava prijava) {
        return PrijavaSadrzajaOdgovor.od(prijava, mestoSadrzajaService.odredi(prijava));
    }
}