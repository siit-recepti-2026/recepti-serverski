package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.LokacijaZahtev;
import rs.ac.uns.ftn.siit.recepti.model.Lokacija;
import rs.ac.uns.ftn.siit.recepti.repository.LokacijaRepository;

@Service
@RequiredArgsConstructor
public class LokacijaService {

    private final LokacijaRepository lokacijaRepository;
    private final GeokodiranjeGrada geokodiranjeGrada;

    //Lokacija se ne menja (@Immutable), pa se ista drzava/region/grad koristi ponovo umesto da se pravi duplikat
    @Transactional
    public Lokacija pronadjiIliNapravi(LokacijaZahtev zahtev) {
        return pronadjiIliNapravi(zahtev, false);
    }

    @Transactional
    public Lokacija pronadjiIliNapraviPoreklo(LokacijaZahtev zahtev) {
        return pronadjiIliNapravi(zahtev, true);
    }

    private Lokacija pronadjiIliNapravi(LokacijaZahtev zahtev, boolean geokodirajGrad) {
        String drzava = zahtev.drzava().trim();
        String region = prazanUNull(zahtev.region());
        String grad = prazanUNull(zahtev.grad());

        return lokacijaRepository.findFirstByDrzavaAndRegionAndGradIgnoreCase(drzava, region, grad)
                .orElseGet(() -> {
                    var koordinate = new GeokodiranjeGrada.Koordinate(
                            zahtev.geografskaSirina(), zahtev.geografskaDuzina());
                    if (geokodirajGrad && grad != null) {
                        koordinate = geokodiranjeGrada.nadji(drzava, grad, koordinate).orElse(koordinate);
                    }
                    return lokacijaRepository.save(new Lokacija(
                            drzava, region, grad, koordinate.sirina(), koordinate.duzina()));
                });
    }

    private String prazanUNull(String vrednost) {
        return vrednost == null || vrednost.isBlank() ? null : vrednost.trim();
    }
}
