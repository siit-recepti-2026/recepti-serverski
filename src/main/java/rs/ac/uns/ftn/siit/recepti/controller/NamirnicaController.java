package rs.ac.uns.ftn.siit.recepti.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.siit.recepti.dto.NamirnicaOdgovor;
import rs.ac.uns.ftn.siit.recepti.service.NamirnicaService;

import java.util.List;

//Predefinisana lista namirnica, dostupna i bez prijave
@RestController
@RequestMapping("/api/namirnice")
@RequiredArgsConstructor
public class NamirnicaController {

    private final NamirnicaService namirnicaService;

    @GetMapping
    public List<NamirnicaOdgovor> aktivne() {
        return namirnicaService.aktivne();
    }
}