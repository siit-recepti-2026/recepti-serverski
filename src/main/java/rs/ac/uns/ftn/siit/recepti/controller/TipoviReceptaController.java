package rs.ac.uns.ftn.siit.recepti.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.siit.recepti.dto.TipoviReceptaOdgovor;
import rs.ac.uns.ftn.siit.recepti.service.TipoviReceptaService;

//Tipovi jela, obroka i ishrane za izbor u formama, dostupni i bez prijave (kao lista namirnica)
@RestController
@RequestMapping("/api/tipovi-recepta")
@RequiredArgsConstructor
public class TipoviReceptaController {

    private final TipoviReceptaService tipoviReceptaService;

    @GetMapping
    public TipoviReceptaOdgovor aktivni() {
        return tipoviReceptaService.aktivni();
    }
}
