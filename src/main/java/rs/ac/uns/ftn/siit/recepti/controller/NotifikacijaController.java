package rs.ac.uns.ftn.siit.recepti.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import rs.ac.uns.ftn.siit.recepti.dto.NotifikacijaOdgovor;
import rs.ac.uns.ftn.siit.recepti.exception.NijePronadjenoException;
import rs.ac.uns.ftn.siit.recepti.repository.NotifikacijaRepository;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;
import rs.ac.uns.ftn.siit.recepti.service.TokNotifikacija;

import java.util.List;

@RestController
@RequestMapping("/api/notifikacije")
@RequiredArgsConstructor
public class NotifikacijaController {
    private final NotifikacijaRepository notifikacije;
    private final TokNotifikacija tokNotifikacija;

    @GetMapping
    public List<NotifikacijaOdgovor> moje(@AuthenticationPrincipal Jwt jwt) {
        return notifikacije.findAllByPrimalac_IdOrderByVremeKreiranjaDescIdDesc(primalacId(jwt));
    }

    @GetMapping(value = "/tok", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter tok(@AuthenticationPrincipal Jwt jwt) {
        return tokNotifikacija.otvori(primalacId(jwt), jwt.getExpiresAt());
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void promeniStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                              @Valid @RequestBody StatusZahtev zahtev) {
        if (notifikacije.promeniStatus(id, primalacId(jwt), zahtev.procitana()) == 0) {
            throw new NijePronadjenoException("Notifikacija nije pronađena.");
        }
    }

    private long primalacId(Jwt jwt) {
        return ((Number) jwt.getClaim(JwtService.CLAIM_ID)).longValue();
    }

    public record StatusZahtev(@NotNull Boolean procitana) {
    }
}
