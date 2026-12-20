package rs.ac.uns.ftn.siit.recepti.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptKarticaOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.StranaOdgovor;
import rs.ac.uns.ftn.siit.recepti.service.PretragaService;

//Pretraga recepata (S2-01); dostupna i bez prijave, dozvoljeno u SecurityConfig
@RestController
@RequestMapping("/api/recepti/pretraga")
@RequiredArgsConstructor
public class PretragaController {
    private final PretragaService pretragaService;

    //Npr. GET /api/recepti/pretraga?naziv=pica&strana=0&velicina=12; strane se broje od 0
    @GetMapping
    public StranaOdgovor<ReceptKarticaOdgovor> pretrazi(
            @RequestParam(required = false) String naziv,
            @RequestParam(defaultValue = "0") int strana,
            @RequestParam(defaultValue = "12") int velicina) {
        return pretragaService.pretrazi(naziv, strana, velicina);
    }
}