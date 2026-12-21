package rs.ac.uns.ftn.siit.recepti.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.siit.recepti.dto.AlergenOdgovor;
import rs.ac.uns.ftn.siit.recepti.service.AlergenService;

import java.util.List;

//Predefinisana lista alergena za filter pretrage (S2-03); javna, kao i tipovi recepta
@RestController
@RequestMapping("/api/alergeni")
@RequiredArgsConstructor
public class AlergenController {

    private final AlergenService alergenService;

    @GetMapping
    public List<AlergenOdgovor> aktivni() {
        return alergenService.aktivni();
    }
}