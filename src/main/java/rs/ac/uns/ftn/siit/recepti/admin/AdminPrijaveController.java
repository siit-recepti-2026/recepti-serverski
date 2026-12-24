package rs.ac.uns.ftn.siit.recepti.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//Prijave sadrzaja za administratora; /api/admin/** je u SecurityConfig dozvoljen samo ulozi ADMINISTRATOR (S2-13, S2-14)
@RestController
@RequestMapping("/api/admin/prijave")
@RequiredArgsConstructor
public class AdminPrijaveController {
    private final AdminPrijaveService service;

    @GetMapping
    public List<AdminPrijavaOdgovor> pregled() {
        return service.pregled();
    }

    @PostMapping("/{id}/odluka")
    public AdminPrijavaOdgovor odluci(@PathVariable Long id, @Valid @RequestBody OdlukaOPrijaviZahtev zahtev) {
        return service.odluci(id, zahtev);
    }
}