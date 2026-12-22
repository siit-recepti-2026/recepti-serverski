package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.KorakZahtev;
import rs.ac.uns.ftn.siit.recepti.dto.KreiranjeReceptaZahtev;
import rs.ac.uns.ftn.siit.recepti.dto.NacinPrikazaMape;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptDetaljiOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptNaMapiOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.SastojakZahtev;
import rs.ac.uns.ftn.siit.recepti.exception.NeispravnoPoljeException;
import rs.ac.uns.ftn.siit.recepti.exception.NeuspesnaPrijavaException;
import rs.ac.uns.ftn.siit.recepti.exception.NijePronadjenoException;
import rs.ac.uns.ftn.siit.recepti.model.Fotografija;
import rs.ac.uns.ftn.siit.recepti.model.KorakPripreme;
import rs.ac.uns.ftn.siit.recepti.model.Korisnik;
import rs.ac.uns.ftn.siit.recepti.model.Namirnica;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.model.StavkaRecepta;
import rs.ac.uns.ftn.siit.recepti.model.TipIshrane;
import rs.ac.uns.ftn.siit.recepti.model.TipJela;
import rs.ac.uns.ftn.siit.recepti.model.TipObroka;
import rs.ac.uns.ftn.siit.recepti.repository.FotografijaRepository;
import rs.ac.uns.ftn.siit.recepti.repository.KorisnikRepository;
import rs.ac.uns.ftn.siit.recepti.repository.NamirnicaRepository;
import rs.ac.uns.ftn.siit.recepti.repository.OcenaRepository;
import rs.ac.uns.ftn.siit.recepti.repository.OcenaRepository.OceneRecepta;
import rs.ac.uns.ftn.siit.recepti.repository.ReceptRepository;
import rs.ac.uns.ftn.siit.recepti.repository.TipIshraneRepository;
import rs.ac.uns.ftn.siit.recepti.repository.TipJelaRepository;
import rs.ac.uns.ftn.siit.recepti.repository.TipObrokaRepository;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReceptService {

    private final ReceptRepository receptRepository;
    private final OcenaRepository ocenaRepository;
    private final KorisnikRepository korisnikRepository;
    private final NamirnicaRepository namirnicaRepository;
    private final FotografijaRepository fotografijaRepository;
    private final TipJelaRepository tipJelaRepository;
    private final TipObrokaRepository tipObrokaRepository;
    private final TipIshraneRepository tipIshraneRepository;
    private final LokacijaService lokacijaService;

    @Transactional(readOnly = true)
    public List<ReceptNaMapiOdgovor> zaMapu(NacinPrikazaMape prema) {
        boolean poPoreklu = prema == NacinPrikazaMape.POREKLO;
        List<Recept> recepti = receptRepository.zaMapu(poPoreklu);
        if (recepti.isEmpty()) {
            return List.of();
        }
        Map<Long, OceneRecepta> ocene = ocenaRepository.oceneRecepata(recepti.stream().map(Recept::getId).toList())
                .stream().collect(Collectors.toMap(OceneRecepta::getReceptId, Function.identity()));
        return recepti.stream()
                .map(recept -> {
                    OceneRecepta ocena = ocene.get(recept.getId());
                    return ReceptNaMapiOdgovor.od(recept,
                            poPoreklu ? recept.getPoreklo() : recept.getRegionAutora(),
                            ocena == null ? 0 : ocena.getProsek(), ocena == null ? 0 : ocena.getBroj());
                })
                .toList();
    }

    //readOnly: samo citanje, a transakcija drzi vezu sa bazom otvorenom dok se ucitavaju
    //sastojci, koraci, fotografije i lokacije (LAZY)
    @Transactional(readOnly = true)
    public ReceptDetaljiOdgovor detalji(Long id) {
        //Uklonjen (logicki obrisan) recept se ponasa kao da ne postoji
        Recept recept = receptRepository.findById(id)
                .filter(r -> !r.isUklonjen())
                .orElseThrow(() -> new NijePronadjenoException("Recept ne postoji"));

        //Isti upit kao za kartice; recept bez ocena nema red u rezultatu
        List<OceneRecepta> ocene = ocenaRepository.oceneRecepata(List.of(id));
        double prosek = ocene.isEmpty() ? 0 : ocene.getFirst().getProsek();
        long broj = ocene.isEmpty() ? 0 : ocene.getFirst().getBroj();

        return ReceptDetaljiOdgovor.od(recept, prosek, broj);
    }

    //Autor je korisnik iz tokena, a region autora je njegov region u trenutku objave,
    //pa kasnija promena regiona na profilu ne menja ovaj recept.
    //Alergeni se ne cuvaju posebno: racunaju se iz namirnica sastojaka pri svakom prikazu.
    //Ako bilo koja provera ne prodje, transakcija se ponistava i nista se ne cuva.
    @Transactional
    public ReceptDetaljiOdgovor kreiraj(Long idKorisnika, KreiranjeReceptaZahtev zahtev) {
        Korisnik autor = korisnikRepository.findById(idKorisnika)
                .filter(Korisnik::isAktiviran)
                .orElseThrow(() -> new NeuspesnaPrijavaException("Sesija vise ne vazi. Prijavite se ponovo."));

        Recept recept = new Recept();
        recept.setNaziv(zahtev.naziv().trim());
        recept.setBrojPorcija(zahtev.brojPorcija());
        recept.setUkupnoVremePripremeMin(zahtev.ukupnoVremePripremeMin());
        recept.setPrica(prazanUNull(zahtev.prica()));
        recept.setVideoUrl(prazanUNull(zahtev.videoUrl()));
        recept.setDatumObjave(LocalDateTime.now());
        recept.setAutor(autor);
        recept.setRegionAutora(autor.getRegion());
        if (zahtev.poreklo() != null) {
            recept.setPoreklo(lokacijaService.pronadjiIliNapraviPoreklo(zahtev.poreklo()));
        }

        recept.setTipJela(tipJela(zahtev.tipJelaId()));
        recept.setTipoviObroka(tipoviObroka(zahtev.tipoviObrokaIds()));
        recept.setTipoviIshrane(tipoviIshrane(zahtev.tipoviIshraneIds()));

        dodajSastojke(recept, zahtev.sastojci());
        dodajKorake(recept, zahtev.koraci());

        //Ista slika ne sme da se pojavi na dva mesta u receptu
        Set<Long> iskorisceneSlike = new HashSet<>();
        recept.setGlavnaFotografija(slobodnaSlika(zahtev.glavnaFotografijaId(), "glavnaFotografijaId", iskorisceneSlike));

        //Recept se cuva pre povezivanja slika, jer slika dodatne fotografije i koraka pokazuje na njega
        receptRepository.save(recept);

        List<Long> dodatne = zahtev.dodatneFotografijeIds() != null ? zahtev.dodatneFotografijeIds() : List.of();
        for (int i = 0; i < dodatne.size(); i++) {
            Fotografija slika = slobodnaSlika(dodatne.get(i), "dodatneFotografijeIds[" + i + "]", iskorisceneSlike);
            slika.setReceptDodatne(recept);
            recept.getDodatneFotografije().add(slika);
        }

        for (int i = 0; i < zahtev.koraci().size(); i++) {
            List<Long> slikeKoraka = zahtev.koraci().get(i).fotografijeIds();
            if (slikeKoraka == null) {
                continue;
            }
            KorakPripreme korak = recept.getKoraci().get(i);
            for (int j = 0; j < slikeKoraka.size(); j++) {
                Fotografija slika = slobodnaSlika(slikeKoraka.get(j),
                        "koraci[" + i + "].fotografijeIds[" + j + "]", iskorisceneSlike);
                slika.setKorak(korak);
                korak.getFotografije().add(slika);
            }
        }

        //Nov recept jos nema ocena
        return ReceptDetaljiOdgovor.od(recept, 0, 0);
    }

    //Recept brise samo autor. Tudji ili vec uklonjen recept daje 404, kao kod brisanja komentara,
    //da se ne otkriva da recept postoji.
    @Transactional
    public void obrisi(Long idKorisnika, Long id) {
        Recept recept = receptRepository.findById(id)
                .filter(r -> !r.isUklonjen())
                .filter(r -> r.getAutor().getId().equals(idKorisnika))
                .orElseThrow(() -> new NijePronadjenoException("Recept ne postoji"));
        ukloni(recept);
    }

    //Logicko brisanje: recept ostaje u bazi zbog ocena, komentara, prijava i notifikacija koje ga
    //pominju, ali ga svi upiti preskacu (uklonjen = false). Koristice ga i odluka o prijavi (S2-14).
    public void ukloni(Recept recept) {
        recept.setUklonjen(true);
    }

    private TipJela tipJela(Long id) {
        return tipJelaRepository.findById(id)
                .filter(TipJela::isAktivan)
                .orElseThrow(() -> new NeispravnoPoljeException("tipJelaId", "Izabrani tip jela ne postoji"));
    }

    private Set<TipObroka> tipoviObroka(List<Long> ids) {
        Set<TipObroka> tipovi = new HashSet<>();
        for (Long id : new LinkedHashSet<>(ids)) {
            tipovi.add(tipObrokaRepository.findById(id)
                    .filter(TipObroka::isAktivan)
                    .orElseThrow(() -> new NeispravnoPoljeException("tipoviObrokaIds", "Izabrani tip obroka ne postoji")));
        }
        return tipovi;
    }

    private Set<TipIshrane> tipoviIshrane(List<Long> ids) {
        Set<TipIshrane> tipovi = new HashSet<>();
        for (Long id : new LinkedHashSet<>(ids)) {
            tipovi.add(tipIshraneRepository.findById(id)
                    .filter(TipIshrane::isAktivan)
                    .orElseThrow(() -> new NeispravnoPoljeException("tipoviIshraneIds", "Izabrani tip ishrane ne postoji")));
        }
        return tipovi;
    }

    //Namirnica mora biti aktivna i ne sme se ponoviti; kolicina i jedinica idu zajedno
    private void dodajSastojke(Recept recept, List<SastojakZahtev> sastojci) {
        Set<Long> namirnice = new HashSet<>();
        for (int i = 0; i < sastojci.size(); i++) {
            SastojakZahtev zahtev = sastojci.get(i);
            String polje = "sastojci[" + i + "].namirnicaId";
            Namirnica namirnica = namirnicaRepository.findById(zahtev.namirnicaId())
                    .filter(Namirnica::isAktivan)
                    .orElseThrow(() -> new NeispravnoPoljeException(polje, "Izabrana namirnica ne postoji"));
            if (!namirnice.add(namirnica.getId())) {
                throw new NeispravnoPoljeException(polje, "Namirnica " + namirnica.getNaziv() + " je vec navedena");
            }

            StavkaRecepta stavka = new StavkaRecepta();
            stavka.setRecept(recept);
            stavka.setNamirnica(namirnica);
            stavka.setKolicina(zahtev.kolicina());
            //Jedinica bez kolicine se ne cuva, kao i u evidenciji namirnica
            stavka.setMernaJedinica(zahtev.kolicina() != null ? zahtev.mernaJedinica() : null);
            recept.getSastojci().add(stavka);
        }
    }

    //Redni broj koraka je njegov redosled u listi, od 1
    private void dodajKorake(Recept recept, List<KorakZahtev> koraci) {
        for (int i = 0; i < koraci.size(); i++) {
            KorakZahtev zahtev = koraci.get(i);
            KorakPripreme korak = new KorakPripreme();
            korak.setRecept(recept);
            korak.setRedniBroj(i + 1);
            korak.setNaslov(prazanUNull(zahtev.naslov()));
            korak.setOpis(zahtev.opis().trim());
            korak.setTipPripreme(zahtev.tipPripreme());
            korak.setTrajanjeMin(zahtev.trajanjeMin());
            recept.getKoraci().add(korak);
        }
    }

    //Slika mora biti otpremljena, neuklonjena i jos nigde iskoriscena (ni u ovom receptu)
    private Fotografija slobodnaSlika(Long id, String polje, Set<Long> iskoriscene) {
        Fotografija slika = fotografijaRepository.findById(id)
                .filter(f -> !f.isUklonjena())
                .orElseThrow(() -> new NeispravnoPoljeException(polje, "Izabrana fotografija ne postoji"));
        if (!iskoriscene.add(slika.getId()) || fotografijaRepository.jeZauzeta(slika)) {
            throw new NeispravnoPoljeException(polje, "Izabrana fotografija je vec iskoriscena");
        }
        return slika;
    }

    private static String prazanUNull(String vrednost) {
        return vrednost == null || vrednost.isBlank() ? null : vrednost.trim();
    }
}
