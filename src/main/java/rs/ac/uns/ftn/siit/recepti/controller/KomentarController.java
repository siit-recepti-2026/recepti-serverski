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
import rs.ac.uns.ftn.siit.recepti.dto.IzmenaKomentaraZahtev;
import rs.ac.uns.ftn.siit.recepti.dto.KomentarOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.KomentarZahtev;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;
import rs.ac.uns.ftn.siit.recepti.service.KomentarService;

import java.util.List;

//Komentari na recept: citanje je javno, a pisanje, izmena i brisanje traze prijavu
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class KomentarController {

    private final KomentarService komentarService;

    @GetMapping("/recepti/{receptId}/komentari")
    public List<KomentarOdgovor> zaRecept(@PathVariable Long receptId,
                                          @RequestParam(defaultValue = "najnoviji") String redosled) {
        return komentarService.zaRecept(receptId, "najnoviji".equals(redosled));
    }

    @PostMapping("/recepti/{receptId}/komentari")
    @ResponseStatus(HttpStatus.CREATED)
    public KomentarOdgovor dodaj(@AuthenticationPrincipal Jwt jwt, @PathVariable Long receptId,
                                 @Valid @RequestBody KomentarZahtev zahtev) {
        return komentarService.dodaj(korisnikId(jwt), receptId, zahtev);
    }

    @PutMapping("/komentari/{id}")
    public KomentarOdgovor izmeni(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                  @Valid @RequestBody IzmenaKomentaraZahtev zahtev) {
        return komentarService.izmeni(korisnikId(jwt), id, zahtev);
    }

    @DeleteMapping("/komentari/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void obrisi(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        komentarService.obrisi(korisnikId(jwt), id);
    }

    private Long korisnikId(Jwt jwt) {
        return ((Number) jwt.getClaim(JwtService.CLAIM_ID)).longValue();
    }
}