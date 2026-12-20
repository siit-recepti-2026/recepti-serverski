package rs.ac.uns.ftn.siit.recepti.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.siit.recepti.dto.OcenaOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.OcenaZahtev;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;
import rs.ac.uns.ftn.siit.recepti.service.OcenaService;

//Ocena recepta (S2-08); oba endpointa traze prijavu. Prosek i broj ocena za goste su vec u detaljima recepta.
@RestController
@RequestMapping("/api/recepti/{receptId:\\d+}/ocena")
@RequiredArgsConstructor
public class OcenaController {
    private final OcenaService ocenaService;

    @GetMapping
    public OcenaOdgovor moja(@AuthenticationPrincipal Jwt jwt, @PathVariable Long receptId) {
        return ocenaService.zaRecept(receptId, idKorisnika(jwt));
    }

    //PUT, jer isti zahtev i dodaje prvu ocenu i menja postojecu
    @PutMapping
    public OcenaOdgovor oceni(@AuthenticationPrincipal Jwt jwt, @PathVariable Long receptId,
                              @Valid @RequestBody OcenaZahtev zahtev) {
        return ocenaService.oceni(receptId, idKorisnika(jwt), zahtev.vrednost());
    }

    private static Long idKorisnika(Jwt jwt) {
        return ((Number) jwt.getClaim(JwtService.CLAIM_ID)).longValue();
    }
}