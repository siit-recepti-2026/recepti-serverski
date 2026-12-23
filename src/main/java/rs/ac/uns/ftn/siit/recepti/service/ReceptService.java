package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.KorakZahtev;
import rs.ac.uns.ftn.siit.recepti.dto.KreiranjeReceptaZahtev;
import rs.ac.uns.ftn.siit.recepti.dto.NacinPrikazaMape;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptDetaljiOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptNaMapiOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptZaIzmenuOdgovor;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

        return odgovorSaOcenama(recept);
    }

    //Isti upit kao za kartice; recept bez ocena nema red u rezultatu
    private ReceptDetaljiOdgovor odgovorSaOcenama(Recept recept) {
        List<OceneRecepta> ocene = ocenaRepository.oceneRecepata(List.of(recept.getId()));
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
        recept.setDatumObjave(LocalDateTime.now());
        recept.setAutor(autor);
        recept.setRegionAutora(autor.getRegion());

        SlikeRecepta slike = slikeRecepta(recept, zahtev);
        popuni(recept, zahtev);
        recept.setGlavnaFotografija(slike.glavna());

        //Recept se cuva pre povezivanja slika, jer slika dodatne fotografije i koraka pokazuje na njega
        receptRepository.save(recept);
        poveziSlike(recept, slike);

        //Nov recept jos nema ocena
        return ReceptDetaljiOdgovor.od(recept, 0, 0);
    }

    //Podaci za popunjavanje forme za izmenu; vidi ih samo autor (S1-16)
    @Transactional(readOnly = true)
    public ReceptZaIzmenuOdgovor zaIzmenu(Long idKorisnika, Long id) {
        return ReceptZaIzmenuOdgovor.od(receptAutora(idKorisnika, id));
    }

    //Izmena postojeceg recepta (S1-16). Datum objave, region autora, ocene i komentari ostaju isti.
    @Transactional
    public ReceptDetaljiOdgovor izmeni(Long idKorisnika, Long id, KreiranjeReceptaZahtev zahtev) {
        Recept recept = receptAutora(idKorisnika, id);

        Map<Long, Fotografija> stareSlike = trenutneSlike(recept);
        Fotografija staraGlavna = recept.getGlavnaFotografija();
        SlikeRecepta slike = slikeRecepta(recept, zahtev);

        popuni(recept, zahtev);
        recept.setGlavnaFotografija(slike.glavna());
        poveziSlike(recept, slike);

        //Izbacene slike se brisu logicki, kao i zamenjena profilna slika
        Set<Long> zadrzane = slike.sve().stream().map(Fotografija::getId).collect(Collectors.toSet());
        stareSlike.values().stream()
                .filter(slika -> !zadrzane.contains(slika.getId()))
                .forEach(slika -> slika.setUklonjena(true));
        //Zamenjena glavna slika ostaje vezana za recept, da bi prijava te slike i dalje znala gde je bila
        if (!zadrzane.contains(staraGlavna.getId())) {
            staraGlavna.setReceptDodatne(recept);
        }

        receptRepository.flush();
        return odgovorSaOcenama(recept);
    }

    //Recept brise samo autor
    @Transactional
    public void obrisi(Long idKorisnika, Long id) {
        ukloni(receptAutora(idKorisnika, id));
    }

    //Tudji ili vec uklonjen recept daje 404, kao kod brisanja komentara, da se ne otkriva da recept postoji
    private Recept receptAutora(Long idKorisnika, Long id) {
        return receptRepository.findById(id)
                .filter(r -> !r.isUklonjen())
                .filter(r -> r.getAutor().getId().equals(idKorisnika))
                .orElseThrow(() -> new NijePronadjenoException("Recept ne postoji"));
    }

    //Logicko brisanje: recept ostaje u bazi zbog ocena, komentara, prijava i notifikacija koje ga
    //pominju, ali ga svi upiti preskacu (uklonjen = false). Koristice ga i odluka o prijavi (S2-14).
    public void ukloni(Recept recept) {
        recept.setUklonjen(true);
    }

    //Podaci koje autor unosi, isti za nov i za izmenjen recept (bez slika)
    private void popuni(Recept recept, KreiranjeReceptaZahtev zahtev) {
        recept.setNaziv(zahtev.naziv().trim());
        recept.setBrojPorcija(zahtev.brojPorcija());
        recept.setUkupnoVremePripremeMin(zahtev.ukupnoVremePripremeMin());
        recept.setPrica(prazanUNull(zahtev.prica()));
        recept.setVideoUrl(prazanUNull(zahtev.videoUrl()));
        recept.setPoreklo(zahtev.poreklo() != null
                ? lokacijaService.pronadjiIliNapraviPoreklo(zahtev.poreklo()) : null);

        recept.setTipJela(tipJela(recept, zahtev.tipJelaId()));
        recept.setTipoviObroka(tipoviObroka(recept, zahtev.tipoviObrokaIds()));
        recept.setTipoviIshrane(tipoviIshrane(recept, zahtev.tipoviIshraneIds()));

        postaviSastojke(recept, zahtev.sastojci());
        postaviKorake(recept, zahtev.koraci());
    }

    //Bira se samo aktivan tip, ali onaj koji recept vec ima sme da ostane i posle deaktiviranja
    private TipJela tipJela(Recept recept, Long id) {
        return tipJelaRepository.findById(id)
                .filter(tip -> tip.isAktivan()
                        || recept.getTipJela() != null && recept.getTipJela().getId().equals(id))
                .orElseThrow(() -> new NeispravnoPoljeException("tipJelaId", "Izabrani tip jela ne postoji"));
    }

    private Set<TipObroka> tipoviObroka(Recept recept, List<Long> ids) {
        Set<Long> dosadasnji = recept.getTipoviObroka().stream().map(TipObroka::getId).collect(Collectors.toSet());
        Set<TipObroka> tipovi = new HashSet<>();
        for (Long id : new LinkedHashSet<>(ids)) {
            tipovi.add(tipObrokaRepository.findById(id)
                    .filter(tip -> tip.isAktivan() || dosadasnji.contains(id))
                    .orElseThrow(() -> new NeispravnoPoljeException("tipoviObrokaIds", "Izabrani tip obroka ne postoji")));
        }
        return tipovi;
    }

    private Set<TipIshrane> tipoviIshrane(Recept recept, List<Long> ids) {
        Set<Long> dosadasnji = recept.getTipoviIshrane().stream().map(TipIshrane::getId).collect(Collectors.toSet());
        Set<TipIshrane> tipovi = new HashSet<>();
        for (Long id : new LinkedHashSet<>(ids)) {
            tipovi.add(tipIshraneRepository.findById(id)
                    .filter(tip -> tip.isAktivan() || dosadasnji.contains(id))
                    .orElseThrow(() -> new NeispravnoPoljeException("tipoviIshraneIds", "Izabrani tip ishrane ne postoji")));
        }
        return tipovi;
    }

    //Namirnica mora biti aktivna (ili vec u receptu) i ne sme se ponoviti; kolicina i jedinica idu zajedno
    private void postaviSastojke(Recept recept, List<SastojakZahtev> sastojci) {
        Set<Long> dosadasnje = recept.getSastojci().stream()
                .map(stavka -> stavka.getNamirnica().getId()).collect(Collectors.toSet());
        Set<Long> namirnice = new HashSet<>();
        List<StavkaRecepta> nove = new ArrayList<>();
        for (int i = 0; i < sastojci.size(); i++) {
            SastojakZahtev zahtev = sastojci.get(i);
            String polje = "sastojci[" + i + "].namirnicaId";
            Namirnica namirnica = namirnicaRepository.findById(zahtev.namirnicaId())
                    .filter(n -> n.isAktivan() || dosadasnje.contains(n.getId()))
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
            nove.add(stavka);
        }
        //Sastojci se prikazuju po id-ju, pa se svi upisuju iznova da bi vazio redosled iz forme
        recept.getSastojci().clear();
        recept.getSastojci().addAll(nove);
    }

    //Redni broj koraka je njegov redosled u listi, od 1. Postojeci koraci se prepisuju redom,
    //nedostajuci se dodaju, a visak se brise logicki.
    private void postaviKorake(Recept recept, List<KorakZahtev> koraci) {
        List<KorakPripreme> postojeci = aktivniKoraci(recept);
        for (int i = 0; i < koraci.size(); i++) {
            KorakZahtev zahtev = koraci.get(i);
            KorakPripreme korak;
            if (i < postojeci.size()) {
                korak = postojeci.get(i);
            } else {
                korak = new KorakPripreme();
                korak.setRecept(recept);
                recept.getKoraci().add(korak);
            }
            korak.setRedniBroj(i + 1);
            korak.setNaslov(prazanUNull(zahtev.naslov()));
            korak.setOpis(zahtev.opis().trim());
            korak.setTipPripreme(zahtev.tipPripreme());
            korak.setTrajanjeMin(zahtev.trajanjeMin());
        }
        postojeci.stream().skip(koraci.size()).forEach(korak -> korak.setObrisan(true));
    }

    private static List<KorakPripreme> aktivniKoraci(Recept recept) {
        return recept.getKoraci().stream().filter(korak -> !korak.isObrisan()).toList();
    }

    private record SlikeRecepta(Fotografija glavna, List<Fotografija> dodatne, List<List<Fotografija>> koraka) {
        List<Fotografija> sve() {
            return Stream.of(List.of(glavna), dodatne, koraka.stream().flatMap(List::stream).toList())
                    .flatMap(List::stream).toList();
        }
    }

    //Pronalazi i proverava sve slike iz zahteva pre nego sto se bilo sta u receptu promeni
    private SlikeRecepta slikeRecepta(Recept recept, KreiranjeReceptaZahtev zahtev) {
        Map<Long, Fotografija> trenutne = trenutneSlike(recept);
        //Ista slika ne sme da se pojavi na dva mesta u receptu
        Set<Long> iskoriscene = new HashSet<>();

        Fotografija glavna = slika(zahtev.glavnaFotografijaId(), "glavnaFotografijaId", trenutne, iskoriscene);
        List<Fotografija> dodatne = slike(zahtev.dodatneFotografijeIds(), "dodatneFotografijeIds", trenutne, iskoriscene);
        List<List<Fotografija>> koraka = new ArrayList<>();
        for (int i = 0; i < zahtev.koraci().size(); i++) {
            koraka.add(slike(zahtev.koraci().get(i).fotografijeIds(),
                    "koraci[" + i + "].fotografijeIds", trenutne, iskoriscene));
        }
        return new SlikeRecepta(glavna, dodatne, koraka);
    }

    private List<Fotografija> slike(List<Long> ids, String polje, Map<Long, Fotografija> trenutne, Set<Long> iskoriscene) {
        List<Fotografija> slike = new ArrayList<>();
        for (int i = 0; ids != null && i < ids.size(); i++) {
            slike.add(slika(ids.get(i), polje + "[" + i + "]", trenutne, iskoriscene));
        }
        return slike;
    }

    //Slika mora biti otpremljena i neuklonjena, i ili vec u ovom receptu ili jos nigde iskoriscena
    private Fotografija slika(Long id, String polje, Map<Long, Fotografija> trenutne, Set<Long> iskoriscene) {
        Fotografija slika = trenutne.containsKey(id) ? trenutne.get(id) : fotografijaRepository.findById(id)
                .filter(f -> !f.isUklonjena())
                .orElseThrow(() -> new NeispravnoPoljeException(polje, "Izabrana fotografija ne postoji"));
        if (!iskoriscene.add(id) || !trenutne.containsKey(id) && fotografijaRepository.jeZauzeta(slika)) {
            throw new NeispravnoPoljeException(polje, "Izabrana fotografija je vec iskoriscena");
        }
        return slika;
    }

    //Slike koje se trenutno prikazuju u receptu; nov recept ih nema
    private static Map<Long, Fotografija> trenutneSlike(Recept recept) {
        return Stream.of(
                        Stream.ofNullable(recept.getGlavnaFotografija()),
                        recept.getDodatneFotografije().stream(),
                        aktivniKoraci(recept).stream().flatMap(korak -> korak.getFotografije().stream()))
                .flatMap(Function.identity())
                .filter(slika -> !slika.isUklonjena())
                .collect(Collectors.toMap(Fotografija::getId, Function.identity()));
    }

    private void poveziSlike(Recept recept, SlikeRecepta slike) {
        slike.glavna().setReceptDodatne(null);
        slike.glavna().setKorak(null);

        recept.getDodatneFotografije().clear();
        for (Fotografija slika : slike.dodatne()) {
            slika.setReceptDodatne(recept);
            slika.setKorak(null);
            recept.getDodatneFotografije().add(slika);
        }

        List<KorakPripreme> koraci = aktivniKoraci(recept);
        for (int i = 0; i < koraci.size(); i++) {
            KorakPripreme korak = koraci.get(i);
            korak.getFotografije().clear();
            for (Fotografija slika : slike.koraka().get(i)) {
                slika.setKorak(korak);
                slika.setReceptDodatne(null);
                korak.getFotografije().add(slika);
            }
        }
    }

    private static String prazanUNull(String vrednost) {
        return vrednost == null || vrednost.isBlank() ? null : vrednost.trim();
    }
}
