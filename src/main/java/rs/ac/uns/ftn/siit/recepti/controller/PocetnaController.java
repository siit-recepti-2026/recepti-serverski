package rs.ac.uns.ftn.siit.recepti.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptKarticaOdgovor;
import rs.ac.uns.ftn.siit.recepti.service.PocetnaService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;

import java.util.List;

//Recepti za pocetnu stranu: popularni i najnoviji su javni, "mogu da pripremim" trazi prijavu
@RestController
@RequestMapping("/api/recepti")
@RequiredArgsConstructor
public class PocetnaController {

    private final PocetnaService pocetnaService;

    //Najveca prosecna ocena u proteklih mesec dana (podrazumevani prikaz pocetne strane)
    @GetMapping("/popularni")
    public List<ReceptKarticaOdgovor> popularni() {
        return pocetnaService.popularni();
    }

    //Od najnovijeg ka starijem, po datumu objave
    @GetMapping("/najnoviji")
    public List<ReceptKarticaOdgovor> najnoviji() {
        return pocetnaService.najnoviji();
    }

    //Recepti za koje prijavljeni korisnik ima sve namirnice u evidenciji - samo uz prijavu
    @GetMapping("/mogu-da-pripremim")
    public List<ReceptKarticaOdgovor> moguZaPripremu(@AuthenticationPrincipal Jwt jwt) {
        return pocetnaService.moguZaPripremu(((Number) jwt.getClaim(JwtService.CLAIM_ID)).longValue());
    }
}