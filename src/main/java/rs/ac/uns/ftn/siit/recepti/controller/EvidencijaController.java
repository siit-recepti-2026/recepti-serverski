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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.siit.recepti.dto.StavkaEvidencijeOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.StavkaEvidencijeZahtev;
import rs.ac.uns.ftn.siit.recepti.service.EvidencijaService;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;

import java.util.List;

//Evidencija je licna, pa se ciju evidenciju menjamo uvek odredjuje iz tokena, a ne iz adrese
@RestController
@RequestMapping("/api/evidencija")
@RequiredArgsConstructor
public class EvidencijaController {

    private final EvidencijaService evidencijaService;

    @GetMapping
    public List<StavkaEvidencijeOdgovor> moje(@AuthenticationPrincipal Jwt jwt) {
        return evidencijaService.moje(korisnikId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StavkaEvidencijeOdgovor dodaj(@AuthenticationPrincipal Jwt jwt,
                                         @Valid @RequestBody StavkaEvidencijeZahtev zahtev) {
        return evidencijaService.dodaj(korisnikId(jwt), zahtev);
    }

    @PutMapping("/{id}")
    public StavkaEvidencijeOdgovor izmeni(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                          @Valid @RequestBody StavkaEvidencijeZahtev zahtev) {
        return evidencijaService.izmeni(korisnikId(jwt), id, zahtev);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void obrisi(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        evidencijaService.obrisi(korisnikId(jwt), id);
    }

    private Long korisnikId(Jwt jwt) {
        return ((Number) jwt.getClaim(JwtService.CLAIM_ID)).longValue();
    }
}