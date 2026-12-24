package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.IzmenaKomentaraZahtev;
import rs.ac.uns.ftn.siit.recepti.dto.KomentarOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.KomentarZahtev;
import rs.ac.uns.ftn.siit.recepti.exception.NijePronadjenoException;
import rs.ac.uns.ftn.siit.recepti.model.Komentar;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.repository.KomentarRepository;
import rs.ac.uns.ftn.siit.recepti.repository.KorisnikRepository;
import rs.ac.uns.ftn.siit.recepti.repository.ReceptRepository;
import rs.ac.uns.ftn.siit.recepti.exception.NeispravnoPoljeException;
import rs.ac.uns.ftn.siit.recepti.model.Fotografija;
import rs.ac.uns.ftn.siit.recepti.repository.FotografijaRepository;

import java.util.HashSet;
import java.util.Set;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//Diskusija o receptu: komentari, ugnezdeni odgovori, izmena i brisanje svog komentara (S2-09)
@Service
@RequiredArgsConstructor
public class KomentarService {

    private final KomentarRepository komentarRepository;
    private final ReceptRepository receptRepository;
    private final KorisnikRepository korisnikRepository;
    private final FotografijaRepository fotografijaRepository;

    //Komentari recepta kao stablo; redosled vazi za komentare prvog nivoa, odgovori su uvek od najstarijeg
    @Transactional(readOnly = true)
    public List<KomentarOdgovor> zaRecept(Long receptId, boolean najnovijiPrvo) {
        vidljivRecept(receptId);
        Map<Long, KomentarOdgovor> poId = new HashMap<>();
        List<KomentarOdgovor> komentari = new ArrayList<>();

        for (Komentar komentar : komentarRepository.vidljiviZaRecept(receptId)) {
            KomentarOdgovor odgovor = KomentarOdgovor.od(komentar);
            poId.put(odgovor.id(), odgovor);
            if (odgovor.roditeljId() == null) {
                komentari.add(odgovor);
            } else {
                //Roditelj je objavljen pre odgovora, pa je vec u mapi
                KomentarOdgovor roditelj = poId.get(odgovor.roditeljId());
                if (roditelj != null) {
                    roditelj.odgovori().add(odgovor);
                }
            }
        }

        if (najnovijiPrvo) {
            Collections.reverse(komentari);
        }
        return komentari;
    }

    //Novi komentar na recept ili odgovor na postojeci komentar istog recepta
    @Transactional
    public KomentarOdgovor dodaj(Long korisnikId, Long receptId, KomentarZahtev zahtev) {
        Recept recept = vidljivRecept(receptId);
        Komentar komentar = new Komentar();
        if (zahtev.roditeljId() != null) {
            Komentar roditelj = komentarRepository.findByIdAndUklonjenFalse(zahtev.roditeljId())
                    .filter(r -> r.getRecept().getId().equals(receptId))
                    .orElseThrow(() -> new NijePronadjenoException("Komentar na koji odgovarate nije pronadjen"));
            komentar.setRoditelj(roditelj);
        }
        komentar.setRecept(recept);
        komentar.setAutor(korisnikRepository.getReferenceById(korisnikId));
        komentar.setTekst(zahtev.tekst().trim());
        komentar.setDatumObjave(LocalDateTime.now());
        Komentar sacuvan = komentarRepository.save(komentar);
        dodajFotografije(sacuvan, zahtev.fotografijeIds());
        return KomentarOdgovor.od(sacuvan);
    }

    @Transactional
    public KomentarOdgovor izmeni(Long korisnikId, Long id, IzmenaKomentaraZahtev zahtev) {
        Komentar komentar = mojKomentar(korisnikId, id);
        komentar.setTekst(zahtev.tekst().trim());
        komentar.setDatumIzmene(LocalDateTime.now());
        return KomentarOdgovor.od(komentar);
    }

    @Transactional
    public void obrisi(Long korisnikId, Long id) {
        ukloniSaOdgovorima(mojKomentar(korisnikId, id));
    }

    //Logicko brisanje komentara i svih odgovora ispod njega; koristice ga i odluka o prijavi (S2-14)
    public void ukloniSaOdgovorima(Komentar komentar) {
        komentar.setUklonjen(true);
        komentar.getOdgovori().forEach(this::ukloniSaOdgovorima);
    }

    //Fotografija mora biti otpremljena, neuklonjena i jos nigde iskoriscena (ni u ovom komentaru) (S2-10)
    private void dodajFotografije(Komentar komentar, List<Long> fotografijeIds) {
        if (fotografijeIds == null) {
            return;
        }
        Set<Long> iskoriscene = new HashSet<>();
        for (int i = 0; i < fotografijeIds.size(); i++) {
            String polje = "fotografijeIds[" + i + "]";
            Fotografija slika = fotografijaRepository.findById(fotografijeIds.get(i))
                    .filter(f -> !f.isUklonjena())
                    .orElseThrow(() -> new NeispravnoPoljeException(polje, "Izabrana fotografija ne postoji"));
            if (!iskoriscene.add(slika.getId()) || fotografijaRepository.jeZauzeta(slika)) {
                throw new NeispravnoPoljeException(polje, "Izabrana fotografija je vec iskoriscena");
            }
            //Veza se cuva preko fotografije (ona ima kolonu komentar_id), lista u komentaru je samo za odgovor
            slika.setKomentar(komentar);
            komentar.getFotografije().add(slika);
        }
    }

    private Recept vidljivRecept(Long receptId) {
        return receptRepository.findById(receptId)
                .filter(r -> !r.isUklonjen())
                .orElseThrow(() -> new NijePronadjenoException("Recept nije pronadjen"));
    }

    private Komentar mojKomentar(Long korisnikId, Long id) {
        return komentarRepository.findByIdAndAutorIdAndUklonjenFalse(id, korisnikId)
                .orElseThrow(() -> new NijePronadjenoException("Komentar nije pronadjen"));
    }
}