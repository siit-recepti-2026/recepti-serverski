package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.StavkaEvidencijeOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.StavkaEvidencijeZahtev;
import rs.ac.uns.ftn.siit.recepti.exception.NeispravanZahtevException;
import rs.ac.uns.ftn.siit.recepti.exception.NijePronadjenoException;
import rs.ac.uns.ftn.siit.recepti.model.Namirnica;
import rs.ac.uns.ftn.siit.recepti.model.StavkaEvidencije;
import rs.ac.uns.ftn.siit.recepti.repository.KorisnikRepository;
import rs.ac.uns.ftn.siit.recepti.repository.NamirnicaRepository;
import rs.ac.uns.ftn.siit.recepti.repository.StavkaEvidencijeRepository;

import java.util.List;
import java.util.Objects;

//Evidencija namirnica koje korisnik ima - korisnik vidi i menja samo svoje stavke
@Service
@RequiredArgsConstructor
public class EvidencijaService {

    private final StavkaEvidencijeRepository stavkaRepository;
    private final NamirnicaRepository namirnicaRepository;
    private final KorisnikRepository korisnikRepository;

    @Transactional(readOnly = true)
    public List<StavkaEvidencijeOdgovor> moje(Long korisnikId) {
        return stavkaRepository.findByVlasnikIdOrderByNamirnicaNazivAsc(korisnikId).stream()
                .map(StavkaEvidencijeOdgovor::od)
                .toList();
    }

    @Transactional
    public StavkaEvidencijeOdgovor dodaj(Long korisnikId, StavkaEvidencijeZahtev zahtev) {
        StavkaEvidencije stavka = new StavkaEvidencije();
        stavka.setVlasnik(korisnikRepository.getReferenceById(korisnikId));
        popuni(stavka, zahtev);
        return StavkaEvidencijeOdgovor.od(stavkaRepository.save(stavka));
    }

    @Transactional
    public StavkaEvidencijeOdgovor izmeni(Long korisnikId, Long id, StavkaEvidencijeZahtev zahtev) {
        StavkaEvidencije stavka = mojaStavka(korisnikId, id);
        popuni(stavka, zahtev);
        return StavkaEvidencijeOdgovor.od(stavka);
    }

    //Stavka evidencije se brise fizicki, jer je nista drugo ne referencira
    @Transactional
    public void obrisi(Long korisnikId, Long id) {
        stavkaRepository.delete(mojaStavka(korisnikId, id));
    }

    private StavkaEvidencije mojaStavka(Long korisnikId, Long id) {
        return stavkaRepository.findByIdAndVlasnikId(id, korisnikId)
                .orElseThrow(() -> new NijePronadjenoException("Stavka evidencije nije pronadjena"));
    }

    private void popuni(StavkaEvidencije stavka, StavkaEvidencijeZahtev zahtev) {
        Namirnica namirnica = namirnicaRepository.findById(zahtev.namirnicaId())
                .orElseThrow(() -> new NeispravanZahtevException("Izabrana namirnica ne postoji"));
        //Deaktivirana namirnica ne moze da se izabere, ali stavka koja je vec ima moze da se menja
        boolean istaNamirnica = stavka.getNamirnica() != null
                && stavka.getNamirnica().getId().equals(namirnica.getId());
        if (!namirnica.isAktivan() && !istaNamirnica) {
            throw new NeispravanZahtevException("Izabrana namirnica vise nije dostupna");
        }

        //Promenjen rok znaci da obavestenje o isteku roka treba ponovo da se posalje (S2-16)
        if (!Objects.equals(stavka.getRokTrajanja(), zahtev.rokTrajanja())) {
            stavka.setObavestenjePoslato(false);
        }

        stavka.setNamirnica(namirnica);
        stavka.setBrend(zahtev.brend() == null || zahtev.brend().isBlank() ? null : zahtev.brend().trim());
        stavka.setKolicina(zahtev.kolicina());
        stavka.setMernaJedinica(zahtev.mernaJedinica());
        stavka.setRokTrajanja(zahtev.rokTrajanja());
    }
}