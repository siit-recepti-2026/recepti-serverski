package rs.ac.uns.ftn.siit.recepti.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.siit.recepti.dto.KreiranjeReceptaZahtev;
import rs.ac.uns.ftn.siit.recepti.dto.NacinPrikazaMape;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptDetaljiOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptNaMapiOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptZaIzmenuOdgovor;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;
import rs.ac.uns.ftn.siit.recepti.service.ReceptService;

import java.util.List;

//Stranica recepta je javna, kao i pocetna strana, pa detalji ne traze prijavu
@RestController
@RequestMapping("/api/recepti")
@RequiredArgsConstructor
public class ReceptController {

    private final ReceptService receptService;

    @GetMapping("/mapa")
    public List<ReceptNaMapiOdgovor> mapa(
            @RequestParam(defaultValue = "REGION_AUTORA") NacinPrikazaMape prema) {
        return receptService.zaMapu(prema);
    }

    //Samo brojevi, da se ne bi preklapalo sa /popularni, /najnoviji i /mogu-da-pripremim
    @GetMapping("/{id:\\d+}")
    public ReceptDetaljiOdgovor detalji(@PathVariable Long id) {
        return receptService.detalji(id);
    }

    //Kreiranje recepta trazi prijavu; autor se odredjuje iz tokena, a ne iz tela zahteva.
    //Odgovor su detalji sacuvanog recepta, pa veb moze odmah da otvori njegovu stranicu.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReceptDetaljiOdgovor kreiraj(@AuthenticationPrincipal Jwt jwt,
                                        @Valid @RequestBody KreiranjeReceptaZahtev zahtev) {
        Long id = ((Number) jwt.getClaim(JwtService.CLAIM_ID)).longValue();
        return receptService.kreiraj(id, zahtev);
    }

    @GetMapping("/{id:\\d+}/izmena")
    public ReceptZaIzmenuOdgovor zaIzmenu(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        Long idKorisnika = ((Number) jwt.getClaim(JwtService.CLAIM_ID)).longValue();
        return receptService.zaIzmenu(idKorisnika, id);
    }

    //Izmena je dozvoljena samo autoru i prolazi iste provere kao kreiranje (S1-16)
    @PutMapping("/{id:\\d+}")
    public ReceptDetaljiOdgovor izmeni(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                       @Valid @RequestBody KreiranjeReceptaZahtev zahtev) {
        Long idKorisnika = ((Number) jwt.getClaim(JwtService.CLAIM_ID)).longValue();
        return receptService.izmeni(idKorisnika, id, zahtev);
    }

    //Brisanje je logicko i dozvoljeno samo autoru recepta; telo odgovora je prazno
    @DeleteMapping("/{id:\\d+}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void obrisi(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        Long idKorisnika = ((Number) jwt.getClaim(JwtService.CLAIM_ID)).longValue();
        receptService.obrisi(idKorisnika, id);
    }
}
