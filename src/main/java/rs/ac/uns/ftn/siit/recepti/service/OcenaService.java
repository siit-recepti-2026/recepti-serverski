package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.OcenaOdgovor;
import rs.ac.uns.ftn.siit.recepti.exception.NeispravanZahtevException;
import rs.ac.uns.ftn.siit.recepti.exception.NijePronadjenoException;
import rs.ac.uns.ftn.siit.recepti.model.Ocena;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.repository.KorisnikRepository;
import rs.ac.uns.ftn.siit.recepti.repository.OcenaRepository;
import rs.ac.uns.ftn.siit.recepti.repository.OcenaRepository.OceneRecepta;
import rs.ac.uns.ftn.siit.recepti.repository.ReceptRepository;

import java.time.LocalDateTime;
import java.util.List;

//Ocenjivanje recepta (S2-08): korisnik ima najvise jednu ocenu po receptu i moze da je izmeni
@Service
@RequiredArgsConstructor
public class OcenaService {
    private final OcenaRepository ocenaRepository;
    private final ReceptRepository receptRepository;
    private final KorisnikRepository korisnikRepository;

    @Transactional(readOnly = true)
    public OcenaOdgovor zaRecept(Long receptId, Long korisnikId) {
        vidljivRecept(receptId);
        Integer mojaOcena = ocenaRepository.findByReceptIdAndKorisnikId(receptId, korisnikId)
                .map(Ocena::getVrednost)
                .orElse(null);
        return odgovor(receptId, mojaOcena);
    }

    //Prva ocena se dodaje, a svaka sledeca menja postojecu; datum se azurira, jer popularni recepti gledaju poslednjih mesec dana
    @Transactional
    public OcenaOdgovor oceni(Long receptId, Long korisnikId, int vrednost) {
        Recept recept = vidljivRecept(receptId);
        if (recept.getAutor().getId().equals(korisnikId)) {
            throw new NeispravanZahtevException("Ne mozete oceniti svoj recept");
        }
        Ocena ocena = ocenaRepository.findByReceptIdAndKorisnikId(receptId, korisnikId)
                .orElseGet(() -> {
                    Ocena nova = new Ocena();
                    nova.setRecept(recept);
                    nova.setKorisnik(korisnikRepository.getReferenceById(korisnikId));
                    return nova;
                });
        ocena.setVrednost(vrednost);
        ocena.setDatum(LocalDateTime.now());
        ocenaRepository.save(ocena);
        return odgovor(receptId, vrednost);
    }

    //Prosek i broj se racunaju posle cuvanja; Hibernate pre upita sam upise novu ocenu u bazu (flush)
    private OcenaOdgovor odgovor(Long receptId, Integer mojaOcena) {
        List<OceneRecepta> ocene = ocenaRepository.oceneRecepata(List.of(receptId));
        double prosek = ocene.isEmpty() ? 0 : ocene.getFirst().getProsek();
        long broj = ocene.isEmpty() ? 0 : ocene.getFirst().getBroj();
        return new OcenaOdgovor(mojaOcena, prosek, broj);
    }

    //Uklonjen recept se ponasa kao da ne postoji
    private Recept vidljivRecept(Long receptId) {
        return receptRepository.findById(receptId)
                .filter(recept -> !recept.isUklonjen())
                .orElseThrow(() -> new NijePronadjenoException("Recept ne postoji"));
    }
}