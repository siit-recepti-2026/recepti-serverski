package rs.ac.uns.ftn.siit.recepti.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptDetaljiOdgovor;
import rs.ac.uns.ftn.siit.recepti.service.ReceptService;

//Stranica recepta je javna, kao i pocetna strana, pa detalji ne traze prijavu
@RestController
@RequestMapping("/api/recepti")
@RequiredArgsConstructor
public class ReceptController {

    private final ReceptService receptService;

    //Samo brojevi, da se ne bi preklapalo sa /popularni, /najnoviji i /mogu-da-pripremim
    @GetMapping("/{id:\\d+}")
    public ReceptDetaljiOdgovor detalji(@PathVariable Long id) {
        return receptService.detalji(id);
    }
}
