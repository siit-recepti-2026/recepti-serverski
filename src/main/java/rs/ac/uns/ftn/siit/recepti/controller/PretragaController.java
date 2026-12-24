package rs.ac.uns.ftn.siit.recepti.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.siit.recepti.dto.FilteriPretrage;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptKarticaOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.StranaOdgovor;
import rs.ac.uns.ftn.siit.recepti.service.PretragaService;

//Pretraga i filtriranje recepata (S2-01, S2-02); dostupno i bez prijave, dozvoljeno u SecurityConfig
@RestController
@RequestMapping("/api/recepti/pretraga")
@RequiredArgsConstructor
public class PretragaController {
    private final PretragaService pretragaService;

    //Npr. GET /api/recepti/pretraga?naziv=pica&tipObroka=2&tipPripreme=PECENJE&vremeDo=60&strana=0&velicina=12
    @GetMapping
    public StranaOdgovor<ReceptKarticaOdgovor> pretrazi(
            @ModelAttribute FilteriPretrage filteri,
            @RequestParam(defaultValue = "0") int strana,
            @RequestParam(defaultValue = "12") int velicina) {
        return pretragaService.pretrazi(filteri, strana, velicina);
    }
}