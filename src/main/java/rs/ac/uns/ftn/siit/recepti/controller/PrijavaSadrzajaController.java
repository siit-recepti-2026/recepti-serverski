package rs.ac.uns.ftn.siit.recepti.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.siit.recepti.dto.PrijavaSadrzajaOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.PrijavaSadrzajaZahtev;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;
import rs.ac.uns.ftn.siit.recepti.service.PrijavaSadrzajaService;

//Prijave neprikladnog sadrzaja; podnosilac je uvek prijavljeni korisnik iz tokena
@RestController
@RequestMapping("/api/prijave")
@RequiredArgsConstructor
public class PrijavaSadrzajaController {

    private final PrijavaSadrzajaService prijavaSadrzajaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrijavaSadrzajaOdgovor prijavi(@AuthenticationPrincipal Jwt jwt,
                                          @Valid @RequestBody PrijavaSadrzajaZahtev zahtev) {
        return prijavaSadrzajaService.prijavi(korisnikId(jwt), zahtev);
    }

    private Long korisnikId(Jwt jwt) {
        return ((Number) jwt.getClaim(JwtService.CLAIM_ID)).longValue();
    }
}