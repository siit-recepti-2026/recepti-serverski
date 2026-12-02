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
import rs.ac.uns.ftn.siit.recepti.dto.PredlogKategorijeZahtev;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;
import rs.ac.uns.ftn.siit.recepti.service.PredlogKategorijeService;

@RestController
@RequestMapping("/api/predlozi-kategorija")
@RequiredArgsConstructor
public class PredlogKategorijeController {
    private final PredlogKategorijeService servis;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PoslatPredlog podnesi(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PredlogKategorijeZahtev zahtev) {
        long korisnikId = ((Number) jwt.getClaim(JwtService.CLAIM_ID)).longValue();
        return new PoslatPredlog(servis.podnesi(korisnikId, zahtev));
    }

    public record PoslatPredlog(long id) {
    }
}
